package com.daya.erp.reporting;

import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.crm.CustomerRepository;
import com.daya.erp.export.Shipment;
import com.daya.erp.export.ShipmentRepository;
import com.daya.erp.finance.Invoice;
import com.daya.erp.finance.InvoiceRepository;
import com.daya.erp.finance.OrderCosting;
import com.daya.erp.finance.OrderCostingRepository;
import com.daya.erp.inventory.InventoryBalance;
import com.daya.erp.inventory.InventoryBalanceRepository;
import com.daya.erp.inventory.Item;
import com.daya.erp.inventory.ItemRepository;
import com.daya.erp.inventory.MaterialBatchRepository;
import com.daya.erp.maintenance.MachineAsset;
import com.daya.erp.maintenance.MachineAssetRepository;
import com.daya.erp.manufacturing.ProductionOrder;
import com.daya.erp.manufacturing.ProductionOrderRepository;
import com.daya.erp.purchasing.PurchaseOrder;
import com.daya.erp.purchasing.PurchaseOrderRepository;
import com.daya.erp.purchasing.PurchaseRequisition;
import com.daya.erp.purchasing.PurchaseRequisitionRepository;
import com.daya.erp.purchasing.SupplierRepository;
import com.daya.erp.quality.NcrRecord;
import com.daya.erp.quality.NcrRecordRepository;
import com.daya.erp.quality.QualityInspection;
import com.daya.erp.quality.QualityInspectionRepository;
import com.daya.erp.sales.Quotation;
import com.daya.erp.sales.QuotationRepository;
import com.daya.erp.sales.SalesOrder;
import com.daya.erp.sales.SalesOrderRepository;
import com.daya.erp.support.SupportTicketRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final SalesOrderRepository orderRepo;
    private final ProductionOrderRepository prodRepo;
    private final QualityInspectionRepository inspRepo;
    private final NcrRecordRepository ncrRepo;
    private final ShipmentRepository shipmentRepo;
    private final OrderCostingRepository costingRepo;
    private final InventoryBalanceRepository balanceRepo;
    private final PurchaseRequisitionRepository reqRepo;
    private final PurchaseOrderRepository poRepo;
    private final MachineAssetRepository assetRepo;
    private final ItemRepository itemRepo;
    private final CustomerRepository customerRepo;
    private final QuotationRepository quotationRepo;
    private final SupplierRepository supplierRepo;
    private final MaterialBatchRepository batchRepo;
    private final InvoiceRepository invoiceRepo;
    private final SupportTicketRepository ticketRepo;

    public ReportingController(SalesOrderRepository orderRepo, ProductionOrderRepository prodRepo,
                               QualityInspectionRepository inspRepo, NcrRecordRepository ncrRepo,
                               ShipmentRepository shipmentRepo, OrderCostingRepository costingRepo,
                               InventoryBalanceRepository balanceRepo, PurchaseRequisitionRepository reqRepo,
                               PurchaseOrderRepository poRepo, MachineAssetRepository assetRepo,
                               ItemRepository itemRepo, CustomerRepository customerRepo,
                               QuotationRepository quotationRepo, SupplierRepository supplierRepo,
                               MaterialBatchRepository batchRepo, InvoiceRepository invoiceRepo,
                               SupportTicketRepository ticketRepo) {
        this.orderRepo = orderRepo;
        this.prodRepo = prodRepo;
        this.inspRepo = inspRepo;
        this.ncrRepo = ncrRepo;
        this.shipmentRepo = shipmentRepo;
        this.costingRepo = costingRepo;
        this.balanceRepo = balanceRepo;
        this.reqRepo = reqRepo;
        this.poRepo = poRepo;
        this.assetRepo = assetRepo;
        this.itemRepo = itemRepo;
        this.customerRepo = customerRepo;
        this.quotationRepo = quotationRepo;
        this.supplierRepo = supplierRepo;
        this.batchRepo = batchRepo;
        this.invoiceRepo = invoiceRepo;
        this.ticketRepo = ticketRepo;
    }

    @GetMapping("/executive-dashboard")
    public ApiResponse<Map<String, Object>> getExecutiveDashboard() {
        List<SalesOrder> orders = orderRepo.findAll();
        long openOrders = orders.stream()
                .filter(o -> !"COMPLETED".equals(o.getStatus()) && !"CANCELLED".equals(o.getStatus()))
                .count();

        List<ProductionOrder> prods = prodRepo.findAll();
        int totalPlanned = prods.stream().mapToInt(ProductionOrder::getPlannedQty).sum();
        int totalDone = prods.stream().mapToInt(p -> p.getCompletedQty() != null ? p.getCompletedQty() : 0).sum();
        double outputPct = totalPlanned > 0 ? Math.round((totalDone * 1000.0) / totalPlanned) / 10.0 : 0.0;

        List<QualityInspection> insps = inspRepo.findAll();
        int totalInspected = insps.stream().mapToInt(QualityInspection::getInspectedQty).sum();
        int totalDefects = insps.stream().mapToInt(QualityInspection::getDefectiveQty).sum();
        double defectRatePct = totalInspected > 0 ? Math.round((totalDefects * 10000.0) / totalInspected) / 100.0 : 0.0;

        List<Shipment> shipments = shipmentRepo.findAll();
        long dispatched = shipments.stream().filter(s -> s.getActualDispatchDate() != null).count();
        long onTime = shipments.stream().filter(s -> Boolean.TRUE.equals(s.getOnTime())).count();
        double otdPct = dispatched > 0 ? Math.round((onTime * 1000.0) / dispatched) / 10.0 : 100.0;

        BigDecimal inventoryValue = balanceRepo.findAll().stream()
                .map(b -> b.getOnHandQty().multiply(b.getAvgUnitCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

        long openReqs = reqRepo.findAll().stream().filter(r -> "OPEN".equals(r.getStatus())).count();
        long openNcrs = ncrRepo.findAll().stream().filter(n -> !"CLOSED".equals(n.getStatus())).count();
        long pmDueAssets = assetRepo.findAll().stream()
                .filter(a -> "PM_DUE".equals(a.getStatus()) || a.getCurrentOperatingHours() >= a.getNextPmHours()).count();

        List<OrderCosting> costings = costingRepo.findAll();
        BigDecimal totalRevenue = costings.stream().map(OrderCosting::getSalesRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalProfit = costings.stream().map(OrderCosting::getGrossProfit).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> kpis = new LinkedHashMap<String, Object>();
        kpis.put("openOrders", openOrders);
        kpis.put("totalOrders", orders.size());
        kpis.put("productionOutputPct", outputPct);
        kpis.put("defectRatePct", defectRatePct);
        kpis.put("onTimeDeliveryPct", otdPct);
        kpis.put("inventoryValuation", inventoryValue);
        kpis.put("openShortageRequisitions", openReqs);
        kpis.put("openNcrs", openNcrs);
        kpis.put("pmDueAssets", pmDueAssets);
        kpis.put("costedRevenue", totalRevenue);
        kpis.put("costedGrossProfit", totalProfit);
        kpis.put("orderCostings", costings);
        kpis.put("inspections", insps);
        return ApiResponse.ok(kpis);
    }

    @GetMapping("/role-dashboard")
    public ApiResponse<Map<String, Object>> getRoleDashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "system";
        String roleCode = "ERP_ADMIN";
        if (auth != null && auth.getAuthorities() != null) {
            for (GrantedAuthority ga : auth.getAuthorities()) {
                roleCode = ga.getAuthority();
                break;
            }
        }

        List<Item> allItems = itemRepo.findAll();
        List<InventoryBalance> allBalances = balanceRepo.findAll();
        Map<Long, BigDecimal> onHandByItem = new HashMap<Long, BigDecimal>();
        for (InventoryBalance b : allBalances) {
            onHandByItem.merge(b.getItemId(), b.getOnHandQty(), BigDecimal::add);
        }

        List<Item> roleItems = filterItemsForRole(roleCode, allItems);
        List<Item> lowStockItems = roleItems.stream()
                .filter(it -> {
                    BigDecimal onHand = onHandByItem.getOrDefault(it.getId(), BigDecimal.ZERO);
                    return it.getReorderLevel() != null && onHand.compareTo(it.getReorderLevel()) <= 0;
                })
                .collect(Collectors.toList());

        List<SalesOrder> orders = orderRepo.findAll();
        List<Quotation> quotations = quotationRepo.findAll();
        List<PurchaseRequisition> prs = reqRepo.findAll();
        List<PurchaseOrder> pos = poRepo.findAll();
        List<Shipment> shipments = shipmentRepo.findAll();
        List<Invoice> invoices = invoiceRepo.findAll();
        List<ProductionOrder> prodOrders = prodRepo.findAll();
        List<MachineAsset> assets = assetRepo.findAll();

        BigDecimal activePipelineValue = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()) && !"COMPLETED".equals(o.getStatus()))
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal openPoCommitment = pos.stream()
                .filter(p -> !"CANCELLED".equals(p.getStatus()) && !"RECEIVED".equals(p.getStatus()))
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal arOutstanding = invoices.stream()
                .filter(i -> "CUSTOMER_AR".equals(i.getInvoiceType()) && !"PAID".equals(i.getStatus()))
                .map(i -> i.getTotalAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal apOutstanding = invoices.stream()
                .filter(i -> "SUPPLIER_AP".equals(i.getInvoiceType()) && !"PAID".equals(i.getStatus()))
                .map(i -> i.getTotalAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> roleMetrics = new LinkedHashMap<String, Object>();
        roleMetrics.put("activePipelineValue", activePipelineValue);
        roleMetrics.put("draftOrdersCount", orders.stream().filter(o -> "DRAFT".equals(o.getStatus())).count());
        roleMetrics.put("confirmedOrdersCount", orders.stream().filter(o -> "CONFIRMED".equals(o.getStatus()) || "IN_PRODUCTION".equals(o.getStatus())).count());
        roleMetrics.put("activeCustomersCount", customerRepo.findAll().stream().filter(c -> "ACTIVE".equals(c.getStatus())).count());
        roleMetrics.put("openQuotationsCount", quotations.stream().filter(q -> !"EXPIRED".equals(q.getStatus())).count());
        roleMetrics.put("openPrCount", prs.stream().filter(r -> "OPEN".equals(r.getStatus())).count());
        roleMetrics.put("pendingPoApprovalCount", pos.stream().filter(p -> "PENDING_APPROVAL".equals(p.getStatus())).count());
        roleMetrics.put("awaitingReceiptPoCount", pos.stream().filter(p -> "APPROVED".equals(p.getStatus()) || "PARTIALLY_RECEIVED".equals(p.getStatus())).count());
        roleMetrics.put("openPoCommitment", openPoCommitment);
        roleMetrics.put("activeSuppliersCount", supplierRepo.count());
        roleMetrics.put("totalBatchCount", batchRepo.count());
        roleMetrics.put("bookedShipmentsCount", shipments.stream().filter(s -> "BOOKED".equals(s.getStatus())).count());
        roleMetrics.put("inProgressProdCount", prodOrders.stream().filter(p -> "IN_PROGRESS".equals(p.getStatus()) || "RELEASED".equals(p.getStatus())).count());
        roleMetrics.put("pmDueAssetsCount", assets.stream().filter(a -> "PM_DUE".equals(a.getStatus()) || a.getCurrentOperatingHours() >= a.getNextPmHours()).count());
        roleMetrics.put("arOutstanding", arOutstanding);
        roleMetrics.put("apOutstanding", apOutstanding);
        roleMetrics.put("openTicketsCount", ticketRepo.findAll().stream().filter(t -> !"CLOSED".equals(t.getStatus()) && !"RESOLVED".equals(t.getStatus())).count());
        roleMetrics.put("lowStockCount", lowStockItems.size());

        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("username", username);
        payload.put("roleCode", roleCode);
        payload.put("workspaceTitle", getWorkspaceTitle(roleCode));
        payload.put("workspaceSubtitle", getWorkspaceSubtitle(roleCode));
        payload.put("allowedModules", getAllowedModules(roleCode));
        payload.put("itemScopeTitle", getItemScopeTitle(roleCode));
        payload.put("roleItems", roleItems);
        payload.put("lowStockItems", lowStockItems);
        payload.put("roleMetrics", roleMetrics);
        return ApiResponse.ok(payload);
    }

    private List<Item> filterItemsForRole(String roleCode, List<Item> allItems) {
        if ("PROCUREMENT_OFFICER".equals(roleCode)) {
            return allItems.stream()
                    .filter(i -> "FABRIC".equals(i.getItemType()) || "ACCESSORY".equals(i.getItemType()) || "PACKAGING".equals(i.getItemType()))
                    .collect(Collectors.toList());
        }
        if ("SALES_MANAGER".equals(roleCode)) {
            return allItems.stream()
                    .filter(i -> "FINISHED_GOOD".equals(i.getItemType()))
                    .collect(Collectors.toList());
        }
        if ("PRODUCTION_MANAGER".equals(roleCode)) {
            return allItems.stream()
                    .filter(i -> "FABRIC".equals(i.getItemType()) || "ACCESSORY".equals(i.getItemType()) || "FINISHED_GOOD".equals(i.getItemType()))
                    .collect(Collectors.toList());
        }
        if ("QUALITY_INSPECTOR".equals(roleCode)) {
            return allItems.stream()
                    .filter(i -> "FABRIC".equals(i.getItemType()) || "FINISHED_GOOD".equals(i.getItemType()))
                    .collect(Collectors.toList());
        }
        // ERP_ADMIN, WAREHOUSE_OFFICER, ACCOUNTANT, EXECUTIVE see full catalog
        return allItems;
    }

    private List<String> getAllowedModules(String roleCode) {
        switch (roleCode) {
            case "SALES_MANAGER":
                return Arrays.asList("dashboard", "sales", "inventory", "export", "maintenance");
            case "PROCUREMENT_OFFICER":
                return Arrays.asList("dashboard", "purchasing", "inventory", "finance");
            case "WAREHOUSE_OFFICER":
                return Arrays.asList("dashboard", "inventory", "export", "purchasing", "quality");
            case "PRODUCTION_MANAGER":
                return Arrays.asList("dashboard", "manufacturing", "inventory", "quality", "maintenance");
            case "QUALITY_INSPECTOR":
                return Arrays.asList("dashboard", "quality", "manufacturing", "inventory");
            case "ACCOUNTANT":
                return Arrays.asList("dashboard", "finance", "sales", "purchasing", "admin");
            case "EXECUTIVE":
                return Arrays.asList("dashboard", "sales", "finance", "quality", "export", "admin");
            default:
                return Arrays.asList("dashboard", "sales", "purchasing", "inventory", "manufacturing",
                        "quality", "finance", "maintenance", "export", "admin");
        }
    }

    private String getWorkspaceTitle(String roleCode) {
        switch (roleCode) {
            case "SALES_MANAGER": return "Sales & Merchandising Command Center";
            case "PROCUREMENT_OFFICER": return "Procurement & Supply Chain Workspace";
            case "WAREHOUSE_OFFICER": return "Warehouse, Stock & Dispatch Hub";
            case "PRODUCTION_MANAGER": return "Manufacturing & Floor WIP Control";
            case "QUALITY_INSPECTOR": return "Quality Assurance & AQL Workspace";
            case "ACCOUNTANT": return "Finance, Costing & Ledger Hub";
            case "EXECUTIVE": return "Executive Performance Overview";
            default: return "Enterprise ERP Control Tower (Admin)";
        }
    }

    private String getWorkspaceSubtitle(String roleCode) {
        switch (roleCode) {
            case "SALES_MANAGER": return "Buyer pipelines, FOB quotations, finished garment catalog & export order tracking";
            case "PROCUREMENT_OFFICER": return "MRP shortage requisitions, supplier sourcing, PO approvals & raw material reorder alerts";
            case "WAREHOUSE_OFFICER": return "Multi-warehouse inventory, GRN batch barcoding, stock issues & FOB shipment dispatch";
            case "PRODUCTION_MANAGER": return "Sewing line WIP progress, material readiness gates & 500-hr preventive maintenance";
            case "QUALITY_INSPECTOR": return "Incoming fabric checks, inline sewing AQL inspections & NCR/CAPA closure";
            case "ACCOUNTANT": return "6-bucket garment order costing, AR/AP settlement & chart of accounts governance";
            case "EXECUTIVE": return "Cross-plant revenue, gross margins, OTD compliance & enterprise audit oversight";
            default: return "Full-stack oversight across all 10 apparel manufacturing & export ERP modules";
        }
    }

    private String getItemScopeTitle(String roleCode) {
        switch (roleCode) {
            case "SALES_MANAGER": return "Finished Garment Export Catalog (Sales Scope)";
            case "PROCUREMENT_OFFICER": return "Procurable Fabrics, Trims & Packaging Watchlist (SCM Scope)";
            case "WAREHOUSE_OFFICER": return "Physical Warehouse Stock & Bin Inventory (Warehouse Scope)";
            case "PRODUCTION_MANAGER": return "Bill-of-Materials & Floor Output Items (Production Scope)";
            case "QUALITY_INSPECTOR": return "AQL Inspectable Fabrics & Finished Garments (QA Scope)";
            default: return "Enterprise Master Item Catalog (All Categories)";
        }
    }
}
// core update on 2024-03-01
// core update on 2024-09-26
// core update on 2023-11-29
// core update on 2024-05-22
