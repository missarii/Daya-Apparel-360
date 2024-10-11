package com.daya.erp.finance;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.sales.SalesOrder;
import com.daya.erp.sales.SalesOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class FinanceController {

    private final AccountRepository accountRepo;
    private final InvoiceRepository invoiceRepo;
    private final PaymentRepository paymentRepo;
    private final OrderCostingRepository costingRepo;
    private final SalesOrderRepository orderRepo;
    private final AuditService auditService;

    public FinanceController(AccountRepository accountRepo, InvoiceRepository invoiceRepo,
                             PaymentRepository paymentRepo, OrderCostingRepository costingRepo,
                             SalesOrderRepository orderRepo, AuditService auditService) {
        this.accountRepo = accountRepo;
        this.invoiceRepo = invoiceRepo;
        this.paymentRepo = paymentRepo;
        this.costingRepo = costingRepo;
        this.orderRepo = orderRepo;
        this.auditService = auditService;
    }

    @GetMapping("/accounts")
    public ApiResponse<List<Account>> listAccounts() {
        return ApiResponse.ok(accountRepo.findAll());
    }

    @GetMapping("/invoices")
    public ApiResponse<List<Invoice>> listInvoices() {
        return ApiResponse.ok(invoiceRepo.findAllByOrderByIdDesc());
    }

    @GetMapping("/payments")
    public ApiResponse<List<Payment>> listPayments() {
        return ApiResponse.ok(paymentRepo.findAllByOrderByIdDesc());
    }

    public static class CreateInvoiceRequest {
        public String invoiceType = "CUSTOMER_AR";
        public Long salesOrderId;
        public Long purchaseOrderId;
        @NotNull public String partyName;
        @NotNull @Positive public BigDecimal totalAmount;
    }

    @PostMapping("/invoices")
    @PreAuthorize("hasAnyAuthority('ACCOUNTANT','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Invoice> createInvoice(@Valid @RequestBody CreateInvoiceRequest req) {
        Invoice inv = new Invoice();
        inv.setInvoiceNumber(String.format("INV-2024-%04d", invoiceRepo.count() + 1));
        inv.setInvoiceType(req.invoiceType);
        inv.setSalesOrderId(req.salesOrderId);
        inv.setPurchaseOrderId(req.purchaseOrderId);
        inv.setPartyName(req.partyName);
        inv.setInvoiceDate(LocalDate.now());
        inv.setDueDate(LocalDate.now().plusDays(60));
        inv.setTotalAmount(req.totalAmount);
        inv.setStatus("POSTED");
        Invoice saved = invoiceRepo.save(inv);
        auditService.logStatus("INVOICE", saved.getId(), "NEW", "POSTED", "Issued " + saved.getInvoiceNumber());
        return ApiResponse.ok("Invoice posted", saved);
    }

    public static class CreatePaymentRequest {
        @NotNull public Long invoiceId;
        @NotNull @Positive public BigDecimal amount;
        public String paymentMethod = "LC_WIRE";
        public String referenceNo = "TXN-2024-001";
    }

    @PostMapping("/payments")
    @PreAuthorize("hasAnyAuthority('ACCOUNTANT','ERP_ADMIN')")
    @Transactional
    public ApiResponse<Invoice> recordPayment(@Valid @RequestBody CreatePaymentRequest req) {
        Invoice inv = invoiceRepo.findById(req.invoiceId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Invoice not found"));
        Payment p = new Payment();
        p.setPaymentNumber(String.format("PAY-2024-%04d", paymentRepo.count() + 1));
        p.setInvoiceId(inv.getId());
        p.setAmount(req.amount);
        p.setPaymentMethod(req.paymentMethod);
        p.setReferenceNo(req.referenceNo);
        paymentRepo.save(p);

        String old = inv.getStatus();
        inv.setPaidAmount(inv.getPaidAmount().add(req.amount));
        inv.setStatus(inv.getPaidAmount().compareTo(inv.getTotalAmount()) >= 0 ? "PAID" : "PARTIALLY_PAID");
        invoiceRepo.save(inv);
        auditService.logStatus("INVOICE", inv.getId(), old, inv.getStatus(), "Payment recorded: " + req.amount);
        return ApiResponse.ok("Payment recorded", inv);
    }

    @GetMapping("/costing")
    public ApiResponse<List<OrderCosting>> listCostings() {
        return ApiResponse.ok(costingRepo.findAll());
    }

    public static class CostingRequest {
        public Integer goodProducedQty = 10000;
        public BigDecimal fabricCost = new BigDecimal("25000.00");
        public BigDecimal accessoriesCost = new BigDecimal("5000.00");
        public BigDecimal laborCost = new BigDecimal("12000.00");
        public BigDecimal overheadCost = new BigDecimal("4000.00");
        public BigDecimal packagingCost = new BigDecimal("1500.00");
        public BigDecimal exportCost = new BigDecimal("1500.00");
    }

    @PostMapping("/costing/sales-orders/{orderId}/calculate")
    @PreAuthorize("hasAnyAuthority('ACCOUNTANT','ERP_ADMIN')")
    @Transactional
    public ApiResponse<OrderCosting> calculateOrderCosting(@PathVariable Long orderId, @RequestBody(required = false) CostingRequest req) {
        SalesOrder so = orderRepo.findById(orderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Sales order not found"));
        CostingRequest input = req != null ? req : new CostingRequest();

        OrderCosting oc = costingRepo.findBySalesOrderId(orderId).orElseGet(OrderCosting::new);
        oc.setSalesOrderId(so.getId());
        oc.setOrderNumber(so.getOrderNumber());
        oc.setGoodProducedQty(input.goodProducedQty);
        oc.setFabricCost(input.fabricCost);
        oc.setAccessoriesCost(input.accessoriesCost);
        oc.setLaborCost(input.laborCost);
        oc.setOverheadCost(input.overheadCost);
        oc.setPackagingCost(input.packagingCost);
        oc.setExportCost(input.exportCost);

        BigDecimal totalCost = input.fabricCost.add(input.accessoriesCost).add(input.laborCost)
                .add(input.overheadCost).add(input.packagingCost).add(input.exportCost);
        oc.setTotalCost(totalCost);
        oc.setCostPerGarment(totalCost.divide(BigDecimal.valueOf(Math.max(1, input.goodProducedQty)), 2, RoundingMode.HALF_UP));
        oc.setSalesRevenue(so.getTotalAmount());
        BigDecimal grossProfit = so.getTotalAmount().subtract(totalCost);
        oc.setGrossProfit(grossProfit);
        BigDecimal margin = so.getTotalAmount().compareTo(BigDecimal.ZERO) > 0
                ? grossProfit.multiply(BigDecimal.valueOf(100)).divide(so.getTotalAmount(), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        oc.setGrossMarginPct(margin);

        OrderCosting saved = costingRepo.save(oc);
        auditService.logAction("CALC_COSTING", "ORDER_COSTING", saved.getId(),
                "Calculated costing for " + so.getOrderNumber() + ": Cost $" + totalCost + ", Gross Profit $" + grossProfit);
        return ApiResponse.ok("Order costing & profitability calculated", saved);
    }
}
// finance update on 2024-03-17
// finance update on 2024-04-11
// finance update on 2024-07-03
// finance update on 2024-10-11
