package com.daya.erp.sales;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.crm.Customer;
import com.daya.erp.crm.CustomerRepository;
import com.daya.erp.inventory.InventoryService;
import com.daya.erp.manufacturing.BomHeader;
import com.daya.erp.manufacturing.BomHeaderRepository;
import com.daya.erp.manufacturing.BomLine;
import com.daya.erp.project.OrderProject;
import com.daya.erp.project.OrderProjectRepository;
import com.daya.erp.project.ProjectMilestone;
import com.daya.erp.purchasing.PurchaseRequisition;
import com.daya.erp.purchasing.PurchaseRequisitionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SalesController {

    private final CustomerRepository customerRepo;
    private final ProductStyleRepository styleRepo;
    private final QuotationRepository quotationRepo;
    private final SalesOrderRepository orderRepo;
    private final BomHeaderRepository bomRepo;
    private final InventoryService inventoryService;
    private final PurchaseRequisitionRepository reqRepo;
    private final OrderProjectRepository projectRepo;
    private final AuditService auditService;

    public SalesController(CustomerRepository customerRepo, ProductStyleRepository styleRepo,
                           QuotationRepository quotationRepo, SalesOrderRepository orderRepo,
                           BomHeaderRepository bomRepo, InventoryService inventoryService,
                           PurchaseRequisitionRepository reqRepo, OrderProjectRepository projectRepo,
                           AuditService auditService) {
        this.customerRepo = customerRepo;
        this.styleRepo = styleRepo;
        this.quotationRepo = quotationRepo;
        this.orderRepo = orderRepo;
        this.bomRepo = bomRepo;
        this.inventoryService = inventoryService;
        this.reqRepo = reqRepo;
        this.projectRepo = projectRepo;
        this.auditService = auditService;
    }

    @GetMapping("/customers")
    public ApiResponse<List<Customer>> listCustomers() {
        return ApiResponse.ok(customerRepo.findAll());
    }

    public static class CreateCustomerRequest {
        @NotBlank public String customerCode;
        @NotBlank public String customerName;
        public String country = "United Kingdom";
        public String currencyCode = "USD";
        public String paymentTerms = "LC 60 Days";
        public String contactName = "";
        public String contactEmail = "";
        public String shippingAddress = "";
    }

    @PostMapping("/customers")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Customer> createCustomer(@Valid @RequestBody CreateCustomerRequest req) {
        Customer saved = customerRepo.save(new Customer(req.customerCode, req.customerName, req.country,
                req.currencyCode, req.paymentTerms, req.contactName, req.contactEmail, req.shippingAddress));
        auditService.logAction("CREATE_CUSTOMER", "CUSTOMER", saved.getId(), "Registered " + saved.getCustomerName());
        return ApiResponse.ok("Customer registered", saved);
    }

    @PatchMapping("/customers/{id}/status")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    public ApiResponse<Customer> toggleCustomerStatus(@PathVariable Long id) {
        Customer c = customerRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Customer not found"));
        String old = c.getStatus();
        c.setStatus("ACTIVE".equals(old) ? "INACTIVE" : "ACTIVE");
        customerRepo.save(c);
        auditService.logStatus("CUSTOMER", id, old, c.getStatus(), "Toggled customer status");
        return ApiResponse.ok("Customer status updated", c);
    }

    @GetMapping("/styles")
    public ApiResponse<List<ProductStyle>> listStyles() {
        return ApiResponse.ok(styleRepo.findAll());
    }

    @GetMapping("/quotations")
    public ApiResponse<List<Quotation>> listQuotations() {
        return ApiResponse.ok(quotationRepo.findAll());
    }

    public static class CreateQuotationRequest {
        @NotNull public Long customerId;
        @NotNull public Long productStyleId;
        @NotNull @Positive public Integer quantity;
        @NotNull @Positive public BigDecimal quotedUnitPrice;
        public LocalDate validUntil;
    }

    @PostMapping("/quotations")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Quotation> createQuotation(@Valid @RequestBody CreateQuotationRequest req) {
        String quoteNo = String.format("QT-2024-%04d", quotationRepo.count() + 1);
        LocalDate validUntil = req.validUntil != null ? req.validUntil : LocalDate.now().plusDays(30);
        Quotation q = new Quotation(quoteNo, req.customerId, req.productStyleId, req.quantity, req.quotedUnitPrice, validUntil);
        q.setStatus("SENT");
        Quotation saved = quotationRepo.save(q);
        auditService.logAction("CREATE_QUOTATION", "QUOTATION", saved.getId(), "Issued " + saved.getQuoteNumber());
        return ApiResponse.ok("Buyer quotation issued", saved);
    }

    @GetMapping("/sales-orders")
    public ApiResponse<List<SalesOrder>> listOrders() {
        return ApiResponse.ok(orderRepo.findAllByOrderByIdDesc());
    }

    public static class CreateOrderRequest {
        @NotNull public Long customerId;
        @NotNull public Long productStyleId;
        public String customerPoNumber = "BUYER-PO-2024";
        @NotNull @Positive public BigDecimal quantity;
        @NotNull @Positive public BigDecimal unitPrice;
        @NotNull public LocalDate requiredDeliveryDate;
        public String sizeCode = "32";
        public String colorName = "Classic Navy";
    }

    @PostMapping("/sales-orders")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ApiResponse<SalesOrder> createOrder(@Valid @RequestBody CreateOrderRequest req) {
        Customer c = customerRepo.findById(req.customerId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Customer not found"));
        if (!"ACTIVE".equals(c.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "CUSTOMER_INACTIVE", "Customer is inactive");
        }
        LocalDate orderDate = LocalDate.now();
        if (req.requiredDeliveryDate.isBefore(orderDate)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "Required delivery date must not be in the past");
        }
        SalesOrder so = new SalesOrder();
        long nextSeq = orderRepo.count() + 1;
        so.setOrderNumber(String.format("SO-2024-%04d", nextSeq));
        so.setCustomerId(req.customerId);
        so.setCustomerPoNumber(req.customerPoNumber);
        so.setOrderDate(orderDate);
        so.setRequiredDeliveryDate(req.requiredDeliveryDate);
        so.setCurrencyCode(c.getCurrencyCode());
        so.setStatus("DRAFT");

        SalesOrderLine line = new SalesOrderLine();
        line.setSalesOrder(so);
        line.setProductStyleId(req.productStyleId);
        line.setSizeCode(req.sizeCode);
        line.setColorName(req.colorName);
        line.setQuantity(req.quantity);
        line.setUnitPrice(req.unitPrice);
        BigDecimal total = req.quantity.multiply(req.unitPrice).setScale(2, RoundingMode.HALF_UP);
        line.setLineTotal(total);
        so.getLines().add(line);
        so.setTotalAmount(total);

        SalesOrder saved = orderRepo.save(so);
        auditService.logStatus("SALES_ORDER", saved.getId(), "NEW", "DRAFT", "Order created: " + saved.getOrderNumber());
        return ApiResponse.ok("Sales order created successfully", saved);
    }

    @PostMapping("/sales-orders/{id}/confirm")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<Map<String, Object>> confirmOrder(@PathVariable Long id) {
        SalesOrder so = orderRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Sales order not found"));
        if (!"DRAFT".equals(so.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_ORDER_STATE", "Only DRAFT orders can be confirmed");
        }
        Customer c = customerRepo.findById(so.getCustomerId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Customer not found"));
        if (!"ACTIVE".equals(c.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "CUSTOMER_INACTIVE", "Customer is inactive");
        }

        so.setStatus("CONFIRMED");
        orderRepo.save(so);
        auditService.logStatus("SALES_ORDER", so.getId(), "DRAFT", "CONFIRMED", "Confirmed & MRP triggered");

        // MRP Explosion + Stock Reservation + Purchase Requisition generation for shortages
        List<PurchaseRequisition> generatedReqs = new ArrayList<PurchaseRequisition>();
        for (SalesOrderLine line : so.getLines()) {
            BomHeader bom = bomRepo.findFirstByProductStyleIdAndActiveTrue(line.getProductStyleId()).orElse(null);
            if (bom != null) {
                for (BomLine bl : bom.getLines()) {
                    BigDecimal wastageFactor = BigDecimal.ONE.add(bl.getWastagePct().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                    BigDecimal grossRequired = line.getQuantity().multiply(bl.getQtyPerGarment()).multiply(wastageFactor).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal available = inventoryService.getTotalAvailableForItem(bl.getItemId());
                    inventoryService.reserveForOrder(so.getId(), bl.getItemId(), 1L, grossRequired);

                    BigDecimal shortage = grossRequired.subtract(available);
                    if (shortage.compareTo(BigDecimal.ZERO) > 0) {
                        long prSeq = reqRepo.count() + 1;
                        PurchaseRequisition pr = new PurchaseRequisition(
                                String.format("PR-2024-%04d", prSeq),
                                so.getId(), bl.getItemId(), grossRequired, available, shortage);
                        generatedReqs.add(reqRepo.save(pr));
                    }
                }
            }
        }

        // Create or update Project Milestone 1 (Order Confirmation)
        OrderProject project = projectRepo.findBySalesOrderId(so.getId()).orElseGet(() -> {
            OrderProject p = new OrderProject();
            p.setProjectCode("PRJ-" + so.getOrderNumber());
            p.setProjectName("Export Delivery: " + so.getOrderNumber());
            p.setSalesOrderId(so.getId());
            p.setBudgetAmount(so.getTotalAmount().multiply(BigDecimal.valueOf(0.70)).setScale(2, RoundingMode.HALF_UP));
            p.getMilestones().add(new ProjectMilestone(p, 1, "Order Confirmation", "SALES_MANAGER", "COMPLETED"));
            p.getMilestones().add(new ProjectMilestone(p, 2, "Material Procurement", "PROCUREMENT_OFFICER",
                    generatedReqs.isEmpty() ? "COMPLETED" : "IN_PROGRESS"));
            p.getMilestones().add(new ProjectMilestone(p, 3, "Production Start", "PRODUCTION_MANAGER", "PENDING"));
            p.getMilestones().add(new ProjectMilestone(p, 4, "Production Completion", "PRODUCTION_MANAGER", "PENDING"));
            p.getMilestones().add(new ProjectMilestone(p, 5, "Final Inspection", "QUALITY_INSPECTOR", "PENDING"));
            p.getMilestones().add(new ProjectMilestone(p, 6, "Export Shipment", "WAREHOUSE_OFFICER", "PENDING"));
            return projectRepo.save(p);
        });

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("salesOrder", so);
        result.put("generatedRequisitions", generatedReqs);
        result.put("project", project);
        return ApiResponse.ok("Order confirmed and MRP executed", result);
    }

    public static class CancelRequest {
        public String reason = "Cancelled by customer request";
    }

    @PostMapping("/sales-orders/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<SalesOrder> cancelOrder(@PathVariable Long id, @RequestBody(required = false) CancelRequest req) {
        SalesOrder so = orderRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Sales order not found"));
        if ("COMPLETED".equals(so.getStatus()) || "CANCELLED".equals(so.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_ORDER_STATE", "Order cannot be cancelled in status " + so.getStatus());
        }
        String old = so.getStatus();
        String reason = req != null && req.reason != null ? req.reason : "Cancelled by user";
        so.setStatus("CANCELLED");
        so.setCancellationReason(reason);
        orderRepo.save(so);
        inventoryService.releaseOrderReservations(so.getId());
        auditService.logStatus("SALES_ORDER", so.getId(), old, "CANCELLED", reason);
        return ApiResponse.ok("Sales order cancelled and reservations released", so);
    }
}
// sales update on 2023-06-01
// sales update on 2023-09-28
// sales update on 2023-10-06
// sales update on 2023-02-16
// sales update on 2023-02-16
// sales update on 2023-03-10
// sales update on 2023-03-14
// sales update on 2023-05-10
// sales update on 2023-06-21
// sales update on 2024-07-24
