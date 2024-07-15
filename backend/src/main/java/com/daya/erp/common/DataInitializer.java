package com.daya.erp.common;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.crm.Customer;
import com.daya.erp.crm.CustomerRepository;
import com.daya.erp.export.PackingList;
import com.daya.erp.export.PackingListRepository;
import com.daya.erp.export.Shipment;
import com.daya.erp.export.ShipmentRepository;
import com.daya.erp.finance.Account;
import com.daya.erp.finance.AccountRepository;
import com.daya.erp.finance.Invoice;
import com.daya.erp.finance.InvoiceRepository;
import com.daya.erp.finance.OrderCosting;
import com.daya.erp.finance.OrderCostingRepository;
import com.daya.erp.finance.Payment;
import com.daya.erp.finance.PaymentRepository;
import com.daya.erp.inventory.*;
import com.daya.erp.maintenance.MachineAsset;
import com.daya.erp.maintenance.MachineAssetRepository;
import com.daya.erp.maintenance.MaintenanceOrder;
import com.daya.erp.maintenance.MaintenanceOrderRepository;
import com.daya.erp.manufacturing.*;
import com.daya.erp.organization.*;
import com.daya.erp.project.OrderProject;
import com.daya.erp.project.OrderProjectRepository;
import com.daya.erp.project.ProjectMilestone;
import com.daya.erp.purchasing.PurchaseOrder;
import com.daya.erp.purchasing.PurchaseOrderRepository;
import com.daya.erp.purchasing.PurchaseRequisition;
import com.daya.erp.purchasing.PurchaseRequisitionRepository;
import com.daya.erp.purchasing.Supplier;
import com.daya.erp.purchasing.SupplierRepository;
import com.daya.erp.quality.NcrRecord;
import com.daya.erp.quality.NcrRecordRepository;
import com.daya.erp.quality.QualityInspection;
import com.daya.erp.quality.QualityInspectionRepository;
import com.daya.erp.sales.*;
import com.daya.erp.support.ReleaseRecord;
import com.daya.erp.support.ReleaseRecordRepository;
import com.daya.erp.support.SupportTicket;
import com.daya.erp.support.SupportTicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CompanyRepository companyRepo;
    private final FactoryRepository factoryRepo;
    private final DepartmentRepository deptRepo;
    private final ErpUserRepository userRepo;
    private final FiscalPeriodRepository periodRepo;
    private final SystemSettingRepository settingRepo;
    private final CustomerRepository customerRepo;
    private final ProductStyleRepository styleRepo;
    private final QuotationRepository quotationRepo;
    private final ItemRepository itemRepo;
    private final SupplierRepository supplierRepo;
    private final WarehouseRepository warehouseRepo;
    private final InventoryBalanceRepository balanceRepo;
    private final MaterialBatchRepository batchRepo;
    private final StockMovementRepository movementRepo;
    private final BomHeaderRepository bomRepo;
    private final RoutingStepRepository routingRepo;
    private final SalesOrderRepository salesOrderRepo;
    private final ProductionOrderRepository productionOrderRepo;
    private final PurchaseRequisitionRepository purchaseRequisitionRepo;
    private final PurchaseOrderRepository purchaseOrderRepo;
    private final QualityInspectionRepository qualityInspectionRepo;
    private final NcrRecordRepository ncrRecordRepo;
    private final PackingListRepository packingListRepo;
    private final ShipmentRepository shipmentRepo;
    private final OrderCostingRepository orderCostingRepo;
    private final AccountRepository accountRepo;
    private final InvoiceRepository invoiceRepo;
    private final PaymentRepository paymentRepo;
    private final OrderProjectRepository projectRepo;
    private final MachineAssetRepository assetRepo;
    private final MaintenanceOrderRepository maintOrderRepo;
    private final SupportTicketRepository ticketRepo;
    private final ReleaseRecordRepository releaseRepo;
    private final PasswordEncoder encoder;
    private final AuditService auditService;

    public DataInitializer(CompanyRepository companyRepo, FactoryRepository factoryRepo, DepartmentRepository deptRepo,
                           ErpUserRepository userRepo, FiscalPeriodRepository periodRepo, SystemSettingRepository settingRepo,
                           CustomerRepository customerRepo, ProductStyleRepository styleRepo, QuotationRepository quotationRepo,
                           ItemRepository itemRepo, SupplierRepository supplierRepo, WarehouseRepository warehouseRepo,
                           InventoryBalanceRepository balanceRepo, MaterialBatchRepository batchRepo,
                           StockMovementRepository movementRepo, BomHeaderRepository bomRepo, RoutingStepRepository routingRepo,
                           SalesOrderRepository salesOrderRepo, ProductionOrderRepository productionOrderRepo,
                           PurchaseRequisitionRepository purchaseRequisitionRepo, PurchaseOrderRepository purchaseOrderRepo,
                           QualityInspectionRepository qualityInspectionRepo, NcrRecordRepository ncrRecordRepo,
                           PackingListRepository packingListRepo, ShipmentRepository shipmentRepo,
                           OrderCostingRepository orderCostingRepo, AccountRepository accountRepo,
                           InvoiceRepository invoiceRepo, PaymentRepository paymentRepo,
                           OrderProjectRepository projectRepo, MachineAssetRepository assetRepo,
                           MaintenanceOrderRepository maintOrderRepo, SupportTicketRepository ticketRepo,
                           ReleaseRecordRepository releaseRepo, PasswordEncoder encoder, AuditService auditService) {
        this.companyRepo = companyRepo;
        this.factoryRepo = factoryRepo;
        this.deptRepo = deptRepo;
        this.userRepo = userRepo;
        this.periodRepo = periodRepo;
        this.settingRepo = settingRepo;
        this.customerRepo = customerRepo;
        this.styleRepo = styleRepo;
        this.quotationRepo = quotationRepo;
        this.itemRepo = itemRepo;
        this.supplierRepo = supplierRepo;
        this.warehouseRepo = warehouseRepo;
        this.balanceRepo = balanceRepo;
        this.batchRepo = batchRepo;
        this.movementRepo = movementRepo;
        this.bomRepo = bomRepo;
        this.routingRepo = routingRepo;
        this.salesOrderRepo = salesOrderRepo;
        this.productionOrderRepo = productionOrderRepo;
        this.purchaseRequisitionRepo = purchaseRequisitionRepo;
        this.purchaseOrderRepo = purchaseOrderRepo;
        this.qualityInspectionRepo = qualityInspectionRepo;
        this.ncrRecordRepo = ncrRecordRepo;
        this.packingListRepo = packingListRepo;
        this.shipmentRepo = shipmentRepo;
        this.orderCostingRepo = orderCostingRepo;
        this.accountRepo = accountRepo;
        this.invoiceRepo = invoiceRepo;
        this.paymentRepo = paymentRepo;
        this.projectRepo = projectRepo;
        this.assetRepo = assetRepo;
        this.maintOrderRepo = maintOrderRepo;
        this.ticketRepo = ticketRepo;
        this.releaseRepo = releaseRepo;
        this.encoder = encoder;
        this.auditService = auditService;
    }

    @Override
    public void run(String... args) {
        if (companyRepo.count() == 0) {
            seedCoreBaseline();
        }
        seedAdditionalEnterpriseData();
    }

    private void seedCoreBaseline() {
        /* ================================================================
           MASTER DATA
           ================================================================ */
        Company company = companyRepo.save(new Company("DAYA-LK", "Daya Apparel Export (Pvt) Ltd", "USD", "Sri Lanka"));
        Factory factory = factoryRepo.save(new Factory(company.getId(), "FAC-COL-01", "Colombo Main Garment Plant", "Colombo", 4500));

        deptRepo.save(new Department(factory.getId(), "SALES", "Sales & Merchandising"));
        deptRepo.save(new Department(factory.getId(), "SCM", "Purchasing & Warehouse"));
        deptRepo.save(new Department(factory.getId(), "MFG", "Cutting, Sewing & Finishing"));
        deptRepo.save(new Department(factory.getId(), "QA", "Quality Assurance & NCR"));
        deptRepo.save(new Department(factory.getId(), "FIN", "Finance & Costing"));

        // Passwords: admin=admin123, sales=sales@123, others use Daya@2024
        String adminPwHash = encoder.encode("admin123");
        String salesPwHash = encoder.encode("sales@123");
        String pwHash = encoder.encode("Daya@2024");
        userRepo.save(new ErpUser("admin", "Team Leader (ERP Admin)", "admin@dayaapparel.lk", adminPwHash, "ERP_ADMIN", "IT"));
        userRepo.save(new ErpUser("sales", "Nadeesha Perera", "sales@dayaapparel.lk", salesPwHash, "SALES_MANAGER", "SALES"));
        userRepo.save(new ErpUser("procurement", "Kasun Fernando", "procurement@dayaapparel.lk", pwHash, "PROCUREMENT_OFFICER", "SCM"));
        userRepo.save(new ErpUser("warehouse", "Ruwan Silva", "warehouse@dayaapparel.lk", pwHash, "WAREHOUSE_OFFICER", "SCM"));
        userRepo.save(new ErpUser("production", "Chaminda Jayawardena", "production@dayaapparel.lk", pwHash, "PRODUCTION_MANAGER", "MFG"));
        userRepo.save(new ErpUser("quality", "Dilani Wijesinghe", "quality@dayaapparel.lk", pwHash, "QUALITY_INSPECTOR", "QA"));
        userRepo.save(new ErpUser("accountant", "Tharindu Bandara", "finance@dayaapparel.lk", pwHash, "ACCOUNTANT", "FIN"));
        userRepo.save(new ErpUser("executive", "Managing Director", "exec@dayaapparel.lk", pwHash, "EXECUTIVE", "EXEC"));

        periodRepo.save(new FiscalPeriod(company.getId(), "FY2022-Q1", LocalDate.of(2022, 1, 1), LocalDate.of(2022, 3, 31), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2022-Q2", LocalDate.of(2022, 4, 1), LocalDate.of(2022, 6, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2022-Q3", LocalDate.of(2022, 7, 1), LocalDate.of(2022, 9, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2022-Q4", LocalDate.of(2022, 10, 1), LocalDate.of(2022, 12, 31), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2023-Q1", LocalDate.of(2023, 1, 1), LocalDate.of(2023, 3, 31), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2023-Q2", LocalDate.of(2023, 4, 1), LocalDate.of(2023, 6, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2023-Q3", LocalDate.of(2023, 7, 1), LocalDate.of(2023, 9, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2023-Q4", LocalDate.of(2023, 10, 1), LocalDate.of(2023, 12, 31), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2024-Q1", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 31), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2024-Q2", LocalDate.of(2024, 4, 1), LocalDate.of(2024, 6, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2024-Q3", LocalDate.of(2024, 7, 1), LocalDate.of(2024, 9, 30), "CLOSED"));
        periodRepo.save(new FiscalPeriod(company.getId(), "FY2024-Q4", LocalDate.of(2024, 10, 1), LocalDate.of(2024, 12, 31), "OPEN"));

        settingRepo.save(new SystemSetting("AQL_DEFECT_THRESHOLD_PCT", "2.5", "Auto-open NCR when inspection defect rate exceeds 2.5%"));
        settingRepo.save(new SystemSetting("PM_INTERVAL_HOURS", "500", "Default preventive maintenance interval in operating hours"));

        Customer ukBuyer = customerRepo.save(new Customer("CUST-UK-001", "Northbridge Apparel UK Ltd", "United Kingdom",
                "USD", "LC 60 Days", "Oliver Bennett", "oliver.bennett@northbridge.co.uk", "14 Docklands Wharf, London E14"));
        Customer euBuyer = customerRepo.save(new Customer("CUST-EU-002", "Nordic Style Retail GmbH", "Germany",
                "USD", "TT 30 Days", "Hannah Weber", "h.weber@nordicstyle.de", "Hafenstrasse 88, Hamburg"));
        Customer usBuyer = customerRepo.save(new Customer("CUST-US-003", "Atlantic Imports Inc", "United States",
                "USD", "LC 45 Days", "Michael Roberts", "m.roberts@atlanticimports.us", "350 5th Avenue, New York NY 10018"));
        Customer auBuyer = customerRepo.save(new Customer("CUST-AU-004", "Southern Cross Fashion Pty Ltd", "Australia",
                "USD", "TT 45 Days", "Sarah Collins", "s.collins@southerncross.au", "120 King Street, Sydney NSW 2000"));

        ProductStyle chino = styleRepo.save(new ProductStyle("STY-TRS-101", "Classic Chino Export Trouser", "TROUSERS",
                new BigDecimal("22.50"), new BigDecimal("7.00")));
        ProductStyle shirt = styleRepo.save(new ProductStyle("STY-SHRT-204", "Oxford Button-Down Shirt", "SHIRTS",
                new BigDecimal("18.00"), new BigDecimal("6.50")));
        ProductStyle dress = styleRepo.save(new ProductStyle("STY-DRS-305", "Summer Print Dress", "DRESSES",
                new BigDecimal("15.00"), new BigDecimal("5.50")));
        ProductStyle jacket = styleRepo.save(new ProductStyle("STY-JKT-406", "Denim Trucker Jacket", "OUTERWEAR",
                new BigDecimal("25.00"), new BigDecimal("9.00")));

        quotationRepo.save(new Quotation("QT-2024-0001", ukBuyer.getId(), chino.getId(), 10000, new BigDecimal("7.00"), LocalDate.now().plusDays(30)));

        Item fabric = itemRepo.save(new Item("FAB-TWL-01", "Cotton Twill Chino Fabric 280GSM", "FABRIC", "METER",
                new BigDecimal("1.6667"), new BigDecimal("5000")));
        Item buttons = itemRepo.save(new Item("ACC-BTN-01", "4-Hole Horn Resin Button", "ACCESSORY", "PCS",
                new BigDecimal("0.0500"), new BigDecimal("10000")));
        Item zipper = itemRepo.save(new Item("ACC-ZIP-01", "YKK Brass Trouser Zipper 18cm", "ACCESSORY", "PCS",
                new BigDecimal("0.2500"), new BigDecimal("2000")));
        Item thread = itemRepo.save(new Item("ACC-THR-01", "Polyester Core Spun Sewing Thread", "ACCESSORY", "METER",
                new BigDecimal("0.0025"), new BigDecimal("50000")));
        Item poplin = itemRepo.save(new Item("FAB-POP-02", "Cotton Poplin Shirting Fabric", "FABRIC", "METER",
                new BigDecimal("1.4500"), new BigDecimal("8000")));
        Item shirtingBtn = itemRepo.save(new Item("ACC-BTN-03", "Resin Shirt Buttons 12mm", "ACCESSORY", "PCS",
                new BigDecimal("0.0300"), new BigDecimal("20000")));
        Item viscose = itemRepo.save(new Item("FAB-VIS-03", "Viscose Crepe Dress Fabric", "FABRIC", "METER",
                new BigDecimal("2.1000"), new BigDecimal("4000")));
        Item denim = itemRepo.save(new Item("FAB-DEN-04", "12oz Indigo Denim Fabric", "FABRIC", "METER",
                new BigDecimal("3.2000"), new BigDecimal("3000")));
        Item rivet = itemRepo.save(new Item("ACC-RVT-05", "Copper Denim Rivets", "ACCESSORY", "PCS",
                new BigDecimal("0.0800"), new BigDecimal("15000")));

        supplierRepo.save(new Supplier("SUP-TEX-01", "Lanka Heritage Textiles", "Sri Lanka", 10));
        supplierRepo.save(new Supplier("SUP-TRM-02", "YKK Lanka Trims (Pvt) Ltd", "Sri Lanka", 7));
        supplierRepo.save(new Supplier("SUP-IND-03", "Indian Cotton Mills Ltd", "India", 14));
        supplierRepo.save(new Supplier("SUP-CN-04", "Guangzhou Trims Co.", "China", 21));

        Warehouse rmWh = warehouseRepo.save(new Warehouse("WH-RM-01", "Colombo Raw Material Warehouse", "RAW_MATERIAL"));
        warehouseRepo.save(new Warehouse("WH-FG-01", "Colombo Finished Goods Warehouse", "FINISHED_GOODS"));

        balanceRepo.save(new InventoryBalance(rmWh.getId(), fabric.getId(), new BigDecimal("12000"), BigDecimal.ZERO, new BigDecimal("1.6667")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), buttons.getId(), new BigDecimal("50000"), BigDecimal.ZERO, new BigDecimal("0.0500")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), zipper.getId(), new BigDecimal("15000"), BigDecimal.ZERO, new BigDecimal("0.2500")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), thread.getId(), new BigDecimal("250000"), BigDecimal.ZERO, new BigDecimal("0.0025")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), poplin.getId(), new BigDecimal("8000"), BigDecimal.ZERO, new BigDecimal("1.4500")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), shirtingBtn.getId(), new BigDecimal("20000"), BigDecimal.ZERO, new BigDecimal("0.0300")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), viscose.getId(), new BigDecimal("4000"), BigDecimal.ZERO, new BigDecimal("2.1000")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), denim.getId(), new BigDecimal("3000"), BigDecimal.ZERO, new BigDecimal("3.2000")));
        balanceRepo.save(new InventoryBalance(rmWh.getId(), rivet.getId(), new BigDecimal("15000"), BigDecimal.ZERO, new BigDecimal("0.0800")));

        movementRepo.save(new StockMovement(rmWh.getId(), fabric.getId(), "ADJUSTMENT_IN", new BigDecimal("12000"),
                new BigDecimal("1.6667"), "OPENING_STOCK", "OPEN-2024", "Opening physical stock count", "system"));

        BomHeader bomChino = new BomHeader();
        bomChino.setProductStyleId(chino.getId());
        bomChino.setBomVersion("V1.0");
        bomChino.getLines().add(new BomLine(bomChino, fabric.getId(), new BigDecimal("1.5000"), BigDecimal.ZERO));
        bomChino.getLines().add(new BomLine(bomChino, buttons.getId(), new BigDecimal("4.0000"), BigDecimal.ZERO));
        bomChino.getLines().add(new BomLine(bomChino, zipper.getId(), new BigDecimal("1.0000"), BigDecimal.ZERO));
        bomChino.getLines().add(new BomLine(bomChino, thread.getId(), new BigDecimal("20.0000"), BigDecimal.ZERO));
        bomRepo.save(bomChino);

        BomHeader bomShirt = new BomHeader();
        bomShirt.setProductStyleId(shirt.getId());
        bomShirt.setBomVersion("V1.0");
        bomShirt.getLines().add(new BomLine(bomShirt, poplin.getId(), new BigDecimal("1.1000"), BigDecimal.ZERO));
        bomShirt.getLines().add(new BomLine(bomShirt, shirtingBtn.getId(), new BigDecimal("6.0000"), BigDecimal.ZERO));
        bomShirt.getLines().add(new BomLine(bomShirt, thread.getId(), new BigDecimal("15.0000"), BigDecimal.ZERO));
        bomRepo.save(bomShirt);

        BomHeader bomDress = new BomHeader();
        bomDress.setProductStyleId(dress.getId());
        bomDress.setBomVersion("V1.0");
        bomDress.getLines().add(new BomLine(bomDress, viscose.getId(), new BigDecimal("1.3000"), BigDecimal.ZERO));
        bomDress.getLines().add(new BomLine(bomDress, thread.getId(), new BigDecimal("18.0000"), BigDecimal.ZERO));
        bomRepo.save(bomDress);

        BomHeader bomJacket = new BomHeader();
        bomJacket.setProductStyleId(jacket.getId());
        bomJacket.setBomVersion("V1.0");
        bomJacket.getLines().add(new BomLine(bomJacket, denim.getId(), new BigDecimal("1.6000"), BigDecimal.ZERO));
        bomJacket.getLines().add(new BomLine(bomJacket, rivet.getId(), new BigDecimal("10.0000"), BigDecimal.ZERO));
        bomJacket.getLines().add(new BomLine(bomJacket, zipper.getId(), new BigDecimal("1.0000"), BigDecimal.ZERO));
        bomJacket.getLines().add(new BomLine(bomJacket, thread.getId(), new BigDecimal("22.0000"), BigDecimal.ZERO));
        bomRepo.save(bomJacket);

        List<ProductStyle> allStyles = Arrays.asList(chino, shirt, dress, jacket);
        for (ProductStyle ps : allStyles) {
            routingRepo.save(new RoutingStep(ps.getId(), 10, "CUTTING", "Fabric Spreading & Cutting", new BigDecimal("3.50")));
            routingRepo.save(new RoutingStep(ps.getId(), 20, "SEWING", "Assembly & Overlock Sewing", new BigDecimal("14.00")));
            routingRepo.save(new RoutingStep(ps.getId(), 30, "FINISHING", "Thread Trimming & Pressing", new BigDecimal("3.00")));
            routingRepo.save(new RoutingStep(ps.getId(), 40, "PACKING", "Folding, Tagging & Carton Packing", new BigDecimal("2.00")));
        }

        /* ================================================================
           TRANSACTIONAL DATA 2022-2024
           ================================================================ */
        List<SalesOrder> allOrders = new ArrayList<>();
        allOrders.add(createSalesOrder("SO-2022-0001", ukBuyer.getId(), "NB-UK-2022-001", LocalDate.of(2022, 2, 15),
                LocalDate.of(2022, 5, 1), "USD", "COMPLETED", chino.getId(), "32", "Classic Navy",
                new BigDecimal("5000"), new BigDecimal("7.00"), new BigDecimal("35000.00")));
        allOrders.add(createSalesOrder("SO-2022-0002", euBuyer.getId(), "NS-DE-2022-010", LocalDate.of(2022, 3, 10),
                LocalDate.of(2022, 6, 5), "USD", "COMPLETED", shirt.getId(), "M", "Classic White",
                new BigDecimal("3000"), new BigDecimal("6.50"), new BigDecimal("19500.00")));
        allOrders.add(createSalesOrder("SO-2022-0003", auBuyer.getId(), "SC-AU-2022-055", LocalDate.of(2022, 5, 20),
                LocalDate.of(2022, 8, 10), "USD", "COMPLETED", dress.getId(), "S", "Floral Print",
                new BigDecimal("2000"), new BigDecimal("5.50"), new BigDecimal("11000.00")));
        allOrders.add(createSalesOrder("SO-2022-0004", usBuyer.getId(), "AI-US-2022-200", LocalDate.of(2022, 8, 5),
                LocalDate.of(2022, 11, 15), "USD", "CANCELLED", jacket.getId(), "M", "Indigo",
                new BigDecimal("1000"), new BigDecimal("9.00"), new BigDecimal("9000.00")));

        allOrders.add(createSalesOrder("SO-2023-0001", ukBuyer.getId(), "NB-UK-2023-015", LocalDate.of(2023, 1, 20),
                LocalDate.of(2023, 4, 10), "USD", "COMPLETED", chino.getId(), "32", "Classic Navy",
                new BigDecimal("8000"), new BigDecimal("7.00"), new BigDecimal("56000.00")));
        allOrders.add(createSalesOrder("SO-2023-0002", euBuyer.getId(), "NS-DE-2023-040", LocalDate.of(2023, 2, 10),
                LocalDate.of(2023, 5, 20), "USD", "COMPLETED", shirt.getId(), "L", "Light Blue",
                new BigDecimal("5000"), new BigDecimal("6.50"), new BigDecimal("32500.00")));
        allOrders.add(createSalesOrder("SO-2023-0003", auBuyer.getId(), "SC-AU-2023-088", LocalDate.of(2023, 4, 5),
                LocalDate.of(2023, 7, 20), "USD", "COMPLETED", dress.getId(), "M", "Ocean Print",
                new BigDecimal("4000"), new BigDecimal("5.50"), new BigDecimal("22000.00")));
        allOrders.add(createSalesOrder("SO-2023-0004", ukBuyer.getId(), "NB-UK-2023-060", LocalDate.of(2023, 6, 12),
                LocalDate.of(2023, 9, 5), "USD", "COMPLETED", jacket.getId(), "L", "Indigo",
                new BigDecimal("3000"), new BigDecimal("9.00"), new BigDecimal("27000.00")));
        allOrders.add(createSalesOrder("SO-2023-0005", usBuyer.getId(), "AI-US-2023-310", LocalDate.of(2023, 8, 1),
                LocalDate.of(2023, 11, 10), "USD", "COMPLETED", chino.getId(), "34", "Olive",
                new BigDecimal("6000"), new BigDecimal("7.00"), new BigDecimal("42000.00")));
        allOrders.add(createSalesOrder("SO-2023-0006", euBuyer.getId(), "NS-DE-2023-095", LocalDate.of(2023, 10, 5),
                LocalDate.of(2024, 1, 15), "USD", "CANCELLED", shirt.getId(), "S", "Classic White",
                new BigDecimal("2000"), new BigDecimal("6.50"), new BigDecimal("13000.00")));

        allOrders.add(createSalesOrder("SO-2024-0001", ukBuyer.getId(), "NB-UK-TRS-10000", LocalDate.now(),
                LocalDate.now().plusDays(45), "USD", "DRAFT", chino.getId(), "32", "Classic Navy",
                new BigDecimal("10000"), new BigDecimal("7.00"), new BigDecimal("70000.00")));
        allOrders.add(createSalesOrder("SO-2024-0002", euBuyer.getId(), "NS-DE-2024-110", LocalDate.of(2024, 1, 15),
                LocalDate.of(2024, 4, 10), "USD", "CONFIRMED", shirt.getId(), "M", "Light Blue",
                new BigDecimal("4000"), new BigDecimal("6.50"), new BigDecimal("26000.00")));
        allOrders.add(createSalesOrder("SO-2024-0003", auBuyer.getId(), "SC-AU-2024-150", LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 6, 15), "USD", "CONFIRMED", dress.getId(), "S", "Ocean Print",
                new BigDecimal("3000"), new BigDecimal("5.50"), new BigDecimal("16500.00")));
        allOrders.add(createSalesOrder("SO-2024-0004", usBuyer.getId(), "AI-US-2024-420", LocalDate.of(2024, 5, 10),
                LocalDate.of(2024, 8, 20), "USD", "CONFIRMED", jacket.getId(), "M", "Indigo",
                new BigDecimal("2500"), new BigDecimal("9.00"), new BigDecimal("22500.00")));
        allOrders.add(createSalesOrder("SO-2024-0005", ukBuyer.getId(), "NB-UK-TRS-12000", LocalDate.of(2024, 9, 1),
                LocalDate.of(2024, 12, 20), "USD", "CONFIRMED", chino.getId(), "32", "Classic Navy",
                new BigDecimal("12000"), new BigDecimal("7.00"), new BigDecimal("84000.00")));

        for (SalesOrder o : allOrders) {
            salesOrderRepo.save(o);
        }

        // ---- Production Orders + Operations ----
        for (SalesOrder o : allOrders) {
            if (!"COMPLETED".equals(o.getStatus()) && !"CONFIRMED".equals(o.getStatus())) continue;
            ProductionOrder po = new ProductionOrder();
            po.setProdOrderNumber("PRO-" + o.getOrderNumber().substring(3));
            po.setSalesOrderId(o.getId());
            po.setProductStyleId(o.getLines().get(0).getProductStyleId());
            po.setProductionLine("LINE-A1");
            Integer planned = o.getLines().get(0).getQuantity().intValue();
            po.setPlannedQty(planned);
            Integer completed = "COMPLETED".equals(o.getStatus()) ? planned : (int) (planned * 0.85);
            po.setCompletedQty(completed);
            po.setPlannedStartDate(o.getOrderDate());
            po.setPlannedEndDate(o.getRequiredDeliveryDate().minusDays(7));
            po.setStatus("COMPLETED".equals(o.getStatus()) ? "COMPLETED" : "IN_PROGRESS");
            productionOrderRepo.save(po);
        }

        // ---- Purchase Requisitions (shortages) ----
        Supplier supTex = supplierRepo.findAll().stream()
                .filter(s -> "SUP-TEX-01".equals(s.getSupplierCode())).findFirst().get();

        PurchaseRequisition pr1 = new PurchaseRequisition(
                "PR-2024-0001",
                allOrders.stream().filter(o -> "SO-2024-0001".equals(o.getOrderNumber())).findFirst().get().getId(),
                fabric.getId(), new BigDecimal("15000"), new BigDecimal("12000"), new BigDecimal("3000"));
        pr1.setStatus("OPEN");
        purchaseRequisitionRepo.save(pr1);

        PurchaseRequisition pr2 = new PurchaseRequisition(
                "PR-2024-0002",
                allOrders.stream().filter(o -> "SO-2024-0005".equals(o.getOrderNumber())).findFirst().get().getId(),
                fabric.getId(), new BigDecimal("18000"), new BigDecimal("12000"), new BigDecimal("6000"));
        pr2.setStatus("OPEN");
        purchaseRequisitionRepo.save(pr2);

        // ---- Purchase Orders ----
        PurchaseOrder po1 = new PurchaseOrder();
        po1.setPoNumber("PO-2024-0001");
        po1.setSupplierId(supTex.getId());
        po1.setRequisitionId(pr1.getId());
        po1.setItemId(fabric.getId());
        po1.setOrderedQty(new BigDecimal("3000"));
        po1.setReceivedQty(new BigDecimal("3000"));
        po1.setUnitPrice(new BigDecimal("1.6667"));
        po1.setTotalAmount(new BigDecimal("5000.00"));
        po1.setExpectedDeliveryDate(LocalDate.of(2024, 10, 20));
        po1.setStatus("RECEIVED");
        purchaseOrderRepo.save(po1);

        PurchaseOrder po2 = new PurchaseOrder();
        po2.setPoNumber("PO-2024-0002");
        po2.setSupplierId(supTex.getId());
        po2.setRequisitionId(pr2.getId());
        po2.setItemId(fabric.getId());
        po2.setOrderedQty(new BigDecimal("6000"));
        po2.setReceivedQty(new BigDecimal("0"));
        po2.setUnitPrice(new BigDecimal("1.6667"));
        po2.setTotalAmount(new BigDecimal("10000.00"));
        po2.setExpectedDeliveryDate(LocalDate.of(2024, 11, 15));
        po2.setStatus("APPROVED");
        purchaseOrderRepo.save(po2);

        // ---- Quality Inspections ----
        for (SalesOrder o : allOrders) {
            if (!"COMPLETED".equals(o.getStatus())) continue;
            Integer inspected = o.getLines().get(0).getQuantity().intValue();
            double defectRate;
            String on = o.getOrderNumber();
            if ("SO-2022-0001".equals(on)) defectRate = 1.2;
            else if ("SO-2022-0002".equals(on)) defectRate = 0.8;
            else if ("SO-2022-0003".equals(on)) defectRate = 2.1;
            else if ("SO-2023-0001".equals(on)) defectRate = 1.5;
            else if ("SO-2023-0002".equals(on)) defectRate = 3.4;
            else if ("SO-2023-0003".equals(on)) defectRate = 0.9;
            else if ("SO-2023-0004".equals(on)) defectRate = 2.8;
            else if ("SO-2023-0005".equals(on)) defectRate = 1.1;
            else defectRate = 1.8;
            Integer defective = (int) Math.round(inspected * defectRate / 100.0);

            QualityInspection qi = new QualityInspection();
            qi.setInspectionNumber("QC-" + o.getOrderNumber().substring(3));
            qi.setSalesOrderId(o.getId());
            qi.setProductionOrderId(o.getId());
            qi.setProductionLine("LINE-A1");
            qi.setStage("FINAL");
            qi.setInspectorName("Dilani Wijesinghe");
            qi.setInspectedQty(inspected);
            qi.setDefectiveQty(defective);
            qi.setDefectRatePct(BigDecimal.valueOf(defectRate));
            qi.setDefectCategory(defective > 0 ? "Stitching" : "None");
            qi.setResult(defective > inspected * 0.05 ? "FAILED" : "PASSED");
            qi.setNotes("Final inspection for " + o.getOrderNumber());
            qualityInspectionRepo.save(qi);

            QualityInspection qi2 = new QualityInspection();
            qi2.setInspectionNumber("QC-IN-" + o.getOrderNumber().substring(3));
            qi2.setSalesOrderId(o.getId());
            qi2.setProductionOrderId(o.getId());
            qi2.setProductionLine("LINE-A1");
            qi2.setStage("INCOMING");
            qi2.setInspectorName("Ruwan Silva");
            qi2.setInspectedQty(inspected);
            qi2.setDefectiveQty(defective / 2);
            qi2.setDefectRatePct(BigDecimal.valueOf(defectRate / 2.0));
            qi2.setDefectCategory(defective > 0 ? "Fabric shade" : "None");
            qi2.setResult("PASSED");
            qi2.setNotes("Incoming fabric inspection");
            qualityInspectionRepo.save(qi2);
        }

        // ---- Shipments ----
        for (SalesOrder o : allOrders) {
            if (!"COMPLETED".equals(o.getStatus())) continue;
            Shipment sh = new Shipment();
            sh.setShipmentNumber("SH-" + o.getOrderNumber().substring(3));
            sh.setSalesOrderId(o.getId());
            sh.setIncoterm("FOB");
            sh.setContainerNumber("CMDU" + String.format("%07d", o.getId()));
            sh.setVesselOrFlight("MSC PELICAN");
            sh.setDestinationPort("Felixstowe, UK");
            sh.setPlannedDispatchDate(o.getRequiredDeliveryDate().minusDays(3));
            sh.setActualDispatchDate(o.getRequiredDeliveryDate().minusDays(2));
            sh.setOnTime(true);
            sh.setStatus("DELIVERED");
            shipmentRepo.save(sh);
        }

        // ---- Order Costings ----
        for (SalesOrder o : allOrders) {
            if (!"COMPLETED".equals(o.getStatus())) continue;
            BigDecimal revenue = o.getTotalAmount();
            BigDecimal fabricCost = revenue.multiply(new BigDecimal("0.35"));
            BigDecimal accessoriesCost = revenue.multiply(new BigDecimal("0.08"));
            BigDecimal laborCost = revenue.multiply(new BigDecimal("0.22"));
            BigDecimal overheadCost = revenue.multiply(new BigDecimal("0.10"));
            BigDecimal packagingCost = revenue.multiply(new BigDecimal("0.05"));
            BigDecimal exportCost = revenue.multiply(new BigDecimal("0.04"));
            BigDecimal totalCost = fabricCost.add(accessoriesCost).add(laborCost).add(overheadCost).add(packagingCost).add(exportCost);
            BigDecimal grossProfit = revenue.subtract(totalCost);
            BigDecimal margin = revenue.compareTo(BigDecimal.ZERO) > 0
                    ? grossProfit.multiply(new BigDecimal("100")).divide(revenue, 2, BigDecimal.ROUND_HALF_UP)
                    : BigDecimal.ZERO;
            OrderCosting oc = new OrderCosting();
            oc.setSalesOrderId(o.getId());
            oc.setOrderNumber(o.getOrderNumber());
            oc.setGoodProducedQty(o.getLines().get(0).getQuantity().intValue());
            oc.setFabricCost(fabricCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setAccessoriesCost(accessoriesCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setLaborCost(laborCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setOverheadCost(overheadCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setPackagingCost(packagingCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setExportCost(exportCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setTotalCost(totalCost.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setCostPerGarment(totalCost.divide(o.getLines().get(0).getQuantity(), 2, BigDecimal.ROUND_HALF_UP));
            oc.setSalesRevenue(revenue);
            oc.setGrossProfit(grossProfit.setScale(2, BigDecimal.ROUND_HALF_UP));
            oc.setGrossMarginPct(margin);
            orderCostingRepo.save(oc);
        }

        // ---- NCR Records ----
        NcrRecord ncr1 = new NcrRecord();
        ncr1.setNcrNumber("NCR-2023-0001");
        ncr1.setProductionOrderId(allOrders.stream().filter(o -> "SO-2023-0002".equals(o.getOrderNumber())).findFirst().get().getId());
        ncr1.setProductionLine("LINE-A1");
        ncr1.setSeverity("MAJOR");
        ncr1.setIssueDescription("Excessive stitching defects on Oxford shirt collar assembly");
        ncr1.setRootCause("Machine tension misalignment on SEWING station #3");
        ncr1.setCorrectiveAction("Re-calibrated machine tension and retrained operator");
        ncr1.setPreventiveAction("Added tension check to hourly QC checklist");
        ncr1.setStatus("CLOSED");
        ncrRecordRepo.save(ncr1);

        NcrRecord ncr2 = new NcrRecord();
        ncr2.setNcrNumber("NCR-2023-0002");
        ncr2.setProductionOrderId(allOrders.stream().filter(o -> "SO-2023-0004".equals(o.getOrderNumber())).findFirst().get().getId());
        ncr2.setProductionLine("LINE-A1");
        ncr2.setSeverity("MINOR");
        ncr2.setIssueDescription("Denim color variance across jacket batch");
        ncr2.setRootCause("Fabric dye lot inconsistency from supplier");
        ncr2.setCorrectiveAction("Segregated affected units for re-dyeing");
        ncr2.setPreventiveAction("Implemented dye lot traceability on GRN");
        ncr2.setStatus("OPEN");
        ncrRecordRepo.save(ncr2);

        // ---- Machine Assets ----
        MachineAsset a1 = new MachineAsset("MAC-JUKI-001", "Juki DDL-8700 Lockstitch Machine #1", "LINE-A1", 500, 480, 0);
        a1.setStatus("OPERATIONAL");
        assetRepo.save(a1);
        MachineAsset a2 = new MachineAsset("MAC-CUT-002", "Eastman Straight Knife Fabric Cutter", "CUTTING-BAY-1", 500, 510, 0);
        a2.setStatus("PM_DUE");
        assetRepo.save(a2);
        MachineAsset a3 = new MachineAsset("MAC-SEW-003", "Brother Overlock Machine #3", "LINE-A1", 500, 220, 0);
        a3.setStatus("OPERATIONAL");
        assetRepo.save(a3);
        MachineAsset a4 = new MachineAsset("MAC-PRS-004", "Steam Pressing Unit #4", "LINE-A1", 500, 180, 0);
        a4.setStatus("OPERATIONAL");
        assetRepo.save(a4);

        // ---- Accounts ----
        accountRepo.save(new Account("1000", "Cash & Bank (USD Export)", "ASSET", new BigDecimal("250000.00")));
        accountRepo.save(new Account("1200", "Accounts Receivable", "ASSET", new BigDecimal("45000.00")));
        accountRepo.save(new Account("1400", "Raw Materials & WIP Inventory", "ASSET", new BigDecimal("26875.40")));
        accountRepo.save(new Account("2000", "Accounts Payable", "LIABILITY", new BigDecimal("15000.00")));
        accountRepo.save(new Account("4000", "Export Garment Sales Revenue", "REVENUE", new BigDecimal("185000.00")));
        accountRepo.save(new Account("5000", "Cost of Goods Manufactured", "EXPENSE", new BigDecimal("118000.00")));

        // ---- Support Ticket ----
        SupportTicket tkt = new SupportTicket();
        tkt.setTicketNumber("TKT-2024-0001");
        tkt.setModuleName("Warehouse & Inventory");
        tkt.setPriority("LOW");
        tkt.setTitle("Enable thermal barcode printer profile for WH-RM-01");
        tkt.setDescription("Configure 4x2 inch roll label dimensions for incoming fabric batch tags.");
        tkt.setReportedBy("warehouse");
        tkt.setStatus("OPEN");
        ticketRepo.save(tkt);

        releaseRepo.save(new ReleaseRecord("v1.0.0", "PRODUCTION", "Initial Daya Apparel 360 full-stack ERP release for Daya Apparel Export (Pvt) Ltd", "DEPLOYED"));
        auditService.logAction("SYSTEM_BOOTSTRAP", "COMPANY", company.getId(), "Seeded Daya Apparel 360 master data & 2022-2024 historical orders");
    }

    /* ================================================================
       IDEMPOTENT RICH ENTERPRISE SEEDER (safe on both fresh & existing DBs)
       ================================================================ */
    private void seedAdditionalEnterpriseData() {
        ensureUser("admin", "Team Leader (ERP Admin)", "admin@dayaapparel.lk", "admin123", "ERP_ADMIN", "IT");
        ensureUser("sales", "Nadeesha Perera", "sales@dayaapparel.lk", "sales@123", "SALES_MANAGER", "SALES");
        ensureUser("procurement", "Kasun Fernando", "procurement@dayaapparel.lk", "Daya@2024", "PROCUREMENT_OFFICER", "SCM");
        ensureUser("warehouse", "Ruwan Silva", "warehouse@dayaapparel.lk", "Daya@2024", "WAREHOUSE_OFFICER", "SCM");
        ensureUser("production", "Chaminda Jayawardena", "production@dayaapparel.lk", "Daya@2024", "PRODUCTION_MANAGER", "MFG");
        ensureUser("quality", "Dilani Wijesinghe", "quality@dayaapparel.lk", "Daya@2024", "QUALITY_INSPECTOR", "QA");
        ensureUser("accountant", "Tharindu Bandara", "finance@dayaapparel.lk", "Daya@2024", "ACCOUNTANT", "FIN");
        ensureUser("executive", "Managing Director", "exec@dayaapparel.lk", "Daya@2024", "EXECUTIVE", "EXEC");

        Warehouse rmWh = ensureWarehouse("WH-RM-01", "Colombo Raw Material Warehouse", "RAW_MATERIAL");
        Warehouse fgWh = ensureWarehouse("WH-FG-01", "Colombo Finished Goods Warehouse", "FINISHED_GOODS");

        // 1. Additional International Customers
        Customer jpBuyer = ensureCustomer("CUST-JP-005", "Tokyo Urban Apparel KK", "Japan", "USD", "TT 30 Days",
                "Kenji Takahashi", "k.takahashi@tokyourban.jp", "3-14-2 Shibuya, Tokyo 150-0002");
        Customer caBuyer = ensureCustomer("CUST-CA-006", "Maple Leaf Outerwear Ltd", "Canada", "USD", "LC 45 Days",
                "Claire Tremblay", "c.tremblay@mapleleafwear.ca", "420 Queen Street West, Toronto ON");

        // 2. Additional Product Styles
        ProductStyle polo = ensureStyle("STY-POLO-507", "Pique Knit Export Polo", "POLOS", new BigDecimal("14.50"), new BigDecimal("5.80"));
        ProductStyle chinoShort = ensureStyle("STY-CHIN-608", "Stretch Slim Chino Short", "SHORTS", new BigDecimal("16.00"), new BigDecimal("6.20"));

        // 3. Additional Packaging, Fabric, Accessory & Finished Goods Items + Balances
        Item carton = ensureItem("PKG-CTN-01", "Export Corrugated Master Carton 5-Ply", "PACKAGING", "PCS", new BigDecimal("1.1500"), new BigDecimal("1000"));
        Item polybag = ensureItem("PKG-PLY-02", "Biodegradable Garment Polybag 14x18", "PACKAGING", "PCS", new BigDecimal("0.0400"), new BigDecimal("15000"));
        Item hangtag = ensureItem("PKG-TAG-03", "Woven Brand Hangtag & Barcode Sticker", "PACKAGING", "PCS", new BigDecimal("0.0600"), new BigDecimal("10000"));
        Item piqueFabric = ensureItem("FAB-PIQ-05", "Combed Cotton Pique Knit 220GSM", "FABRIC", "METER", new BigDecimal("2.0500"), new BigDecimal("3000"));
        Item careLabel = ensureItem("ACC-LBL-04", "Satin Care & Size Main Label", "ACCESSORY", "PCS", new BigDecimal("0.0300"), new BigDecimal("12000"));

        Item fgChino = ensureItem("FG-TRS-101", "Classic Chino Export Trouser (FG)", "FINISHED_GOOD", "PCS", new BigDecimal("4.9000"), new BigDecimal("500"));
        Item fgShirt = ensureItem("FG-SHRT-204", "Oxford Button-Down Shirt (FG)", "FINISHED_GOOD", "PCS", new BigDecimal("4.4500"), new BigDecimal("500"));
        Item fgDress = ensureItem("FG-DRS-305", "Summer Print Dress (FG)", "FINISHED_GOOD", "PCS", new BigDecimal("3.8500"), new BigDecimal("400"));
        Item fgJacket = ensureItem("FG-JKT-406", "Denim Trucker Jacket (FG)", "FINISHED_GOOD", "PCS", new BigDecimal("6.5000"), new BigDecimal("300"));
        Item fgPolo = ensureItem("FG-POLO-507", "Pique Knit Export Polo (FG)", "FINISHED_GOOD", "PCS", new BigDecimal("4.1000"), new BigDecimal("500"));

        ensureBalance(rmWh.getId(), carton.getId(), new BigDecimal("850"), BigDecimal.ZERO, new BigDecimal("1.1500"));
        ensureBalance(rmWh.getId(), polybag.getId(), new BigDecimal("42000"), BigDecimal.ZERO, new BigDecimal("0.0400"));
        ensureBalance(rmWh.getId(), hangtag.getId(), new BigDecimal("6500"), BigDecimal.ZERO, new BigDecimal("0.0600"));
        ensureBalance(rmWh.getId(), piqueFabric.getId(), new BigDecimal("2400"), BigDecimal.ZERO, new BigDecimal("2.0500"));
        ensureBalance(rmWh.getId(), careLabel.getId(), new BigDecimal("35000"), BigDecimal.ZERO, new BigDecimal("0.0300"));

        ensureBalance(fgWh.getId(), fgChino.getId(), new BigDecimal("1250"), new BigDecimal("250"), new BigDecimal("4.9000"));
        ensureBalance(fgWh.getId(), fgShirt.getId(), new BigDecimal("840"), BigDecimal.ZERO, new BigDecimal("4.4500"));
        ensureBalance(fgWh.getId(), fgDress.getId(), new BigDecimal("620"), BigDecimal.ZERO, new BigDecimal("3.8500"));
        ensureBalance(fgWh.getId(), fgJacket.getId(), new BigDecimal("210"), BigDecimal.ZERO, new BigDecimal("6.5000"));
        ensureBalance(fgWh.getId(), fgPolo.getId(), new BigDecimal("950"), BigDecimal.ZERO, new BigDecimal("4.1000"));

        // 4. Additional Quotations
        List<Customer> allCustomers = customerRepo.findAll();
        List<ProductStyle> allStyles = styleRepo.findAll();
        Customer euBuyer = findCust(allCustomers, "CUST-EU-002", jpBuyer);
        Customer usBuyer = findCust(allCustomers, "CUST-US-003", caBuyer);
        Customer auBuyer = findCust(allCustomers, "CUST-AU-004", jpBuyer);
        ProductStyle shirt = findStyle(allStyles, "STY-SHRT-204", polo);
        ProductStyle dress = findStyle(allStyles, "STY-DRS-305", polo);
        ProductStyle jacket = findStyle(allStyles, "STY-JKT-406", chinoShort);

        ensureQuotation("QT-2024-0002", euBuyer.getId(), shirt.getId(), 6000, new BigDecimal("6.60"), LocalDate.now().plusDays(25), "SENT");
        ensureQuotation("QT-2024-0003", usBuyer.getId(), jacket.getId(), 4500, new BigDecimal("9.25"), LocalDate.now().plusDays(40), "ACCEPTED");
        ensureQuotation("QT-2024-0004", auBuyer.getId(), dress.getId(), 5000, new BigDecimal("5.65"), LocalDate.now().plusDays(18), "OPEN");
        ensureQuotation("QT-2024-0005", jpBuyer.getId(), polo.getId(), 8000, new BigDecimal("5.95"), LocalDate.now().plusDays(35), "SENT");
        ensureQuotation("QT-2024-0006", caBuyer.getId(), chinoShort.getId(), 3500, new BigDecimal("6.40"), LocalDate.now().plusDays(20), "OPEN");

        // 5. Additional Suppliers
        Supplier supPkg = ensureSupplier("SUP-PKG-05", "Ceylon Eco Packaging Ltd", "Sri Lanka", 5);
        Supplier supDye = ensureSupplier("SUP-DYE-06", "Colombo Dye & Finish Works", "Sri Lanka", 8);
        Supplier supInd = supplierRepo.findAll().stream().filter(s -> "SUP-IND-03".equals(s.getSupplierCode())).findFirst().orElse(supDye);
        Supplier supTrm = supplierRepo.findAll().stream().filter(s -> "SUP-TRM-02".equals(s.getSupplierCode())).findFirst().orElse(supPkg);

        // 6. Additional PRs & POs
        List<SalesOrder> orders = salesOrderRepo.findAll();
        if (orders.isEmpty()) {
            return;
        }
        SalesOrder so2 = orders.stream().filter(o -> "SO-2024-0002".equals(o.getOrderNumber())).findFirst().orElse(orders.get(0));
        SalesOrder so3 = orders.stream().filter(o -> "SO-2024-0003".equals(o.getOrderNumber())).findFirst().orElse(orders.get(0));
        SalesOrder so5 = orders.stream().filter(o -> "SO-2024-0005".equals(o.getOrderNumber())).findFirst().orElse(orders.get(0));

        ensurePr("PR-2024-0003", so2.getId(), piqueFabric.getId(), new BigDecimal("5000"), new BigDecimal("2400"), new BigDecimal("2600"), "OPEN");
        ensurePr("PR-2024-0004", so5.getId(), carton.getId(), new BigDecimal("2000"), new BigDecimal("850"), new BigDecimal("1150"), "OPEN");
        PurchaseRequisition pr5 = ensurePr("PR-2024-0005", so3.getId(), hangtag.getId(), new BigDecimal("15000"), new BigDecimal("6500"), new BigDecimal("8500"), "CONVERTED");

        Item poplin = itemRepo.findAll().stream().filter(i -> "FAB-POP-02".equals(i.getItemCode())).findFirst().orElse(piqueFabric);
        Item zipper = itemRepo.findAll().stream().filter(i -> "ACC-ZIP-01".equals(i.getItemCode())).findFirst().orElse(careLabel);

        ensurePo("PO-2024-0003", supPkg.getId(), pr5.getId(), hangtag.getId(), new BigDecimal("8500"), BigDecimal.ZERO,
                new BigDecimal("0.0600"), new BigDecimal("510.00"), LocalDate.now().plusDays(5), "PENDING_APPROVAL");
        ensurePo("PO-2024-0004", supInd.getId(), null, poplin.getId(), new BigDecimal("4000"), BigDecimal.ZERO,
                new BigDecimal("1.4500"), new BigDecimal("5800.00"), LocalDate.now().plusDays(4), "APPROVED");
        ensurePo("PO-2024-0005", supTrm.getId(), null, zipper.getId(), new BigDecimal("5000"), new BigDecimal("2000"),
                new BigDecimal("0.2500"), new BigDecimal("1250.00"), LocalDate.now().plusDays(3), "PARTIALLY_RECEIVED");

        // 7. Material Batches & Stock Movements
        Item fabric = itemRepo.findAll().stream().filter(i -> "FAB-TWL-01".equals(i.getItemCode())).findFirst().orElse(piqueFabric);
        Item denim = itemRepo.findAll().stream().filter(i -> "FAB-DEN-04".equals(i.getItemCode())).findFirst().orElse(piqueFabric);
        ensureBatch("BAT-PO-2024-0001-A1", "BC-FAB-TWL-01-A1", fabric.getId(), rmWh.getId(), "RACK-A1", new BigDecimal("3000"));
        ensureBatch("BAT-OPEN-POP-B1", "BC-FAB-POP-02-B1", poplin.getId(), rmWh.getId(), "RACK-B1", new BigDecimal("8000"));
        ensureBatch("BAT-OPEN-DEN-C2", "BC-FAB-DEN-04-C2", denim.getId(), rmWh.getId(), "RACK-C2", new BigDecimal("3000"));
        ensureBatch("BAT-PKG-CTN-D1", "BC-PKG-CTN-01-D1", carton.getId(), rmWh.getId(), "RACK-D1", new BigDecimal("850"));
        ensureBatch("BAT-FG-TRS-F1", "BC-FG-TRS-101-F1", fgChino.getId(), fgWh.getId(), "FG-ZONE-1", new BigDecimal("1250"));

        if (movementRepo.count() <= 1) {
            movementRepo.save(new StockMovement(rmWh.getId(), fabric.getId(), "GOODS_RECEIPT", new BigDecimal("3000"),
                    new BigDecimal("1.6667"), "PURCHASE_ORDER", "PO-2024-0001", "Received Cotton Twill batch", "warehouse"));
            movementRepo.save(new StockMovement(rmWh.getId(), poplin.getId(), "MATERIAL_ISSUE", new BigDecimal("-2200"),
                    new BigDecimal("1.4500"), "PRODUCTION_ORDER", "PRO-2024-0002", "Issued poplin to Sewing Line A1", "warehouse"));
            movementRepo.save(new StockMovement(fgWh.getId(), fgChino.getId(), "TRANSFER_IN", new BigDecimal("1250"),
                    new BigDecimal("4.9000"), "PRODUCTION_ORDER", "PRO-2023-0005", "Completed finished chinos to FG store", "warehouse"));
        }

        // 8. Invoices & Payments
        Invoice inv1 = ensureInvoice("INV-2024-0001", "CUSTOMER_AR", so2.getId(), null, "Nordic Style Retail GmbH",
                LocalDate.now().minusDays(25), LocalDate.now().plusDays(35), new BigDecimal("26000.00"), new BigDecimal("26000.00"), "PAID");
        ensureInvoice("INV-2024-0002", "CUSTOMER_AR", so3.getId(), null, "Southern Cross Fashion Pty Ltd",
                LocalDate.now().minusDays(15), LocalDate.now().plusDays(30), new BigDecimal("16500.00"), new BigDecimal("10000.00"), "PARTIALLY_PAID");
        ensureInvoice("INV-2024-0003", "CUSTOMER_AR", so5.getId(), null, "Northbridge Apparel UK Ltd",
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(55), new BigDecimal("84000.00"), BigDecimal.ZERO, "POSTED");
        ensureInvoice("INV-2024-0004", "SUPPLIER_AP", null, null, "Lanka Heritage Textiles",
                LocalDate.now().minusDays(18), LocalDate.now().plusDays(12), new BigDecimal("5000.00"), new BigDecimal("5000.00"), "PAID");
        ensureInvoice("INV-2024-0005", "SUPPLIER_AP", null, null, "Indian Cotton Mills Ltd",
                LocalDate.now().minusDays(4), LocalDate.now().plusDays(26), new BigDecimal("5800.00"), BigDecimal.ZERO, "POSTED");

        ensurePayment("PAY-2024-0001", inv1.getId(), new BigDecimal("26000.00"), "TT_WIRE", "TT-DE-88341");
        ensurePayment("PAY-2024-0002", inv1.getId(), new BigDecimal("10000.00"), "LC_WIRE", "LC-AU-44102");

        // 9. Order Projects & Milestones
        ensureProject("PRJ-SO-2024-0002", "Export Delivery: SO-2024-0002", so2.getId(), new BigDecimal("18200.00"), "IN_PROGRESS", "COMPLETED", "COMPLETED", "IN_PROGRESS");
        ensureProject("PRJ-SO-2024-0003", "Export Delivery: SO-2024-0003", so3.getId(), new BigDecimal("11550.00"), "IN_PROGRESS", "COMPLETED", "IN_PROGRESS", "PENDING");
        ensureProject("PRJ-SO-2024-0005", "Export Delivery: SO-2024-0005", so5.getId(), new BigDecimal("58800.00"), "ACTIVE", "IN_PROGRESS", "PENDING", "PENDING");

        // 10. Machine Assets & Maintenance Orders
        MachineAsset a5 = ensureMachineAsset("MAC-OVL-005", "Juki MO-6700 High-Speed Overlock #5", "LINE-B1", 500, 390, "OPERATIONAL");
        MachineAsset a6 = ensureMachineAsset("MAC-BTN-006", "Brother LK-1903 Button Sewer #6", "LINE-B1", 500, 525, "PM_DUE");
        MachineAsset cutAsset = assetRepo.findAll().stream().filter(a -> "MAC-CUT-002".equals(a.getAssetCode())).findFirst().orElse(a6);
        MachineAsset jukiAsset = assetRepo.findAll().stream().filter(a -> "MAC-JUKI-001".equals(a.getAssetCode())).findFirst().orElse(a5);

        ensureMaintOrder("MNT-2024-0001", cutAsset.getId(), "PREVENTIVE", "500-hr Preventive Maintenance & Blade Alignment for MAC-CUT-002",
                new BigDecimal("2.5"), new BigDecimal("85.00"), new BigDecimal("40.00"), "OPEN");
        ensureMaintOrder("MNT-2024-0002", jukiAsset.getId(), "BREAKDOWN", "Replaced lockstitch needle bar & calibrated thread tension",
                new BigDecimal("1.5"), new BigDecimal("45.00"), new BigDecimal("30.00"), "COMPLETED");
        ensureMaintOrder("MNT-2024-0003", a6.getId(), "PREVENTIVE", "500-hr Scheduled PM Lubrication & Sensor Check for MAC-BTN-006",
                new BigDecimal("2.0"), new BigDecimal("60.00"), new BigDecimal("35.00"), "OPEN");

        // 11. Packing Lists & Active Booked Shipments
        PackingList pkl1 = ensurePackingList("PKL-2024-0001", so2.getId(), 4000, 100, new BigDecimal("1820.00"), new BigDecimal("1700.00"), new BigDecimal("14.20"));
        PackingList pkl2 = ensurePackingList("PKL-2024-0002", so3.getId(), 3000, 75, new BigDecimal("1360.00"), new BigDecimal("1260.00"), new BigDecimal("10.80"));
        ensureBookedShipment("SHP-2024-0001", so2.getId(), pkl1.getId(), "MSCU-908412-7", "MV Horizon Express V.204", "Hamburg, Germany", LocalDate.now().plusDays(3));
        ensureBookedShipment("SHP-2024-0002", so3.getId(), pkl2.getId(), "HLXU-554120-3", "MV Southern Star V.118", "Sydney, Australia", LocalDate.now().plusDays(5));

        // 12. Support Tickets & Releases
        ensureTicket("TKT-2024-0002", "Sales & CRM", "HIGH", "Add buyer LC expiry reminder alert on draft orders",
                "Notify Sales Manager 14 days prior to LC validity cutoff.", "sales", "OPEN");
        ensureTicket("TKT-2024-0003", "Purchasing & SCM", "MEDIUM", "Sync supplier lead-time calendar with Sri Lanka holidays",
                "Adjust expected PO delivery calculation for local public holidays.", "procurement", "IN_PROGRESS");
        ensureTicket("TKT-2024-0004", "Quality & NCR", "CRITICAL", "AQL 2.5 inline tablet checklist sync optimization",
                "Ensure sewing floor tablets refresh inspection logs automatically.", "quality", "RESOLVED");

        if (releaseRepo.findAll().stream().noneMatch(r -> "v1.1.0".equals(r.getVersion()))) {
            releaseRepo.save(new ReleaseRecord("v1.1.0", "PRODUCTION", "Role-based ERP workspaces, role-scoped catalogs & multi-warehouse analytics", "DEPLOYED"));
        }
    }

    private void ensureUser(String username, String fullName, String email, String rawPassword, String roleCode, String deptCode) {
        if (!userRepo.findByUsername(username).isPresent()) {
            userRepo.save(new ErpUser(username, fullName, email, encoder.encode(rawPassword), roleCode, deptCode));
        }
    }

    private Warehouse ensureWarehouse(String code, String name, String type) {
        return warehouseRepo.findAll().stream().filter(w -> code.equals(w.getWarehouseCode())).findFirst()
                .orElseGet(() -> warehouseRepo.save(new Warehouse(code, name, type)));
    }

    private Customer ensureCustomer(String code, String name, String country, String currency, String terms,
                                    String contact, String email, String addr) {
        return customerRepo.findAll().stream().filter(c -> code.equals(c.getCustomerCode())).findFirst()
                .orElseGet(() -> customerRepo.save(new Customer(code, name, country, currency, terms, contact, email, addr)));
    }

    private ProductStyle ensureStyle(String code, String name, String cat, BigDecimal sam, BigDecimal fob) {
        return styleRepo.findAll().stream().filter(s -> code.equals(s.getStyleCode())).findFirst()
                .orElseGet(() -> styleRepo.save(new ProductStyle(code, name, cat, sam, fob)));
    }

    private Item ensureItem(String code, String name, String type, String uom, BigDecimal cost, BigDecimal reorder) {
        return itemRepo.findAll().stream().filter(i -> code.equals(i.getItemCode())).findFirst()
                .orElseGet(() -> itemRepo.save(new Item(code, name, type, uom, cost, reorder)));
    }

    private void ensureBalance(Long whId, Long itemId, BigDecimal onHand, BigDecimal reserved, BigDecimal avgCost) {
        if (!balanceRepo.findByWarehouseIdAndItemId(whId, itemId).isPresent()) {
            balanceRepo.save(new InventoryBalance(whId, itemId, onHand, reserved, avgCost));
        }
    }

    private void ensureQuotation(String quoteNo, Long custId, Long styleId, int qty, BigDecimal price, LocalDate validUntil, String status) {
        if (quotationRepo.findAll().stream().noneMatch(q -> quoteNo.equals(q.getQuoteNumber()))) {
            Quotation q = new Quotation(quoteNo, custId, styleId, qty, price, validUntil);
            q.setStatus(status);
            quotationRepo.save(q);
        }
    }

    private Supplier ensureSupplier(String code, String name, String country, int leadTime) {
        return supplierRepo.findAll().stream().filter(s -> code.equals(s.getSupplierCode())).findFirst()
                .orElseGet(() -> supplierRepo.save(new Supplier(code, name, country, leadTime)));
    }

    private PurchaseRequisition ensurePr(String reqNo, Long soId, Long itemId, BigDecimal reqQty, BigDecimal avail, BigDecimal shortage, String status) {
        Optional<PurchaseRequisition> existing = purchaseRequisitionRepo.findAll().stream().filter(r -> reqNo.equals(r.getReqNumber())).findFirst();
        if (existing.isPresent()) return existing.get();
        PurchaseRequisition pr = new PurchaseRequisition(reqNo, soId, itemId, reqQty, avail, shortage);
        pr.setStatus(status);
        return purchaseRequisitionRepo.save(pr);
    }

    private void ensurePo(String poNo, Long supId, Long reqId, Long itemId, BigDecimal ordered, BigDecimal received,
                          BigDecimal unitPrice, BigDecimal total, LocalDate eta, String status) {
        if (purchaseOrderRepo.findAll().stream().noneMatch(p -> poNo.equals(p.getPoNumber()))) {
            PurchaseOrder po = new PurchaseOrder();
            po.setPoNumber(poNo);
            po.setSupplierId(supId);
            po.setRequisitionId(reqId);
            po.setItemId(itemId);
            po.setOrderedQty(ordered);
            po.setReceivedQty(received);
            po.setUnitPrice(unitPrice);
            po.setTotalAmount(total);
            po.setExpectedDeliveryDate(eta);
            po.setStatus(status);
            purchaseOrderRepo.save(po);
        }
    }

    private void ensureBatch(String batchNo, String barcode, Long itemId, Long whId, String bin, BigDecimal qty) {
        if (batchRepo.findAll().stream().noneMatch(b -> batchNo.equals(b.getBatchNumber()))) {
            batchRepo.save(new MaterialBatch(batchNo, barcode, itemId, whId, bin, qty));
        }
    }

    private Invoice ensureInvoice(String invNo, String type, Long soId, Long poId, String party, LocalDate invDate,
                                  LocalDate dueDate, BigDecimal total, BigDecimal paid, String status) {
        Optional<Invoice> existing = invoiceRepo.findAll().stream().filter(i -> invNo.equals(i.getInvoiceNumber())).findFirst();
        if (existing.isPresent()) return existing.get();
        Invoice inv = new Invoice();
        inv.setInvoiceNumber(invNo);
        inv.setInvoiceType(type);
        inv.setSalesOrderId(soId);
        inv.setPurchaseOrderId(poId);
        inv.setPartyName(party);
        inv.setInvoiceDate(invDate);
        inv.setDueDate(dueDate);
        inv.setTotalAmount(total);
        inv.setPaidAmount(paid);
        inv.setStatus(status);
        return invoiceRepo.save(inv);
    }

    private void ensurePayment(String payNo, Long invId, BigDecimal amount, String method, String refNo) {
        if (paymentRepo.findAll().stream().noneMatch(p -> payNo.equals(p.getPaymentNumber()))) {
            Payment p = new Payment();
            p.setPaymentNumber(payNo);
            p.setInvoiceId(invId);
            p.setAmount(amount);
            p.setPaymentMethod(method);
            p.setReferenceNo(refNo);
            paymentRepo.save(p);
        }
    }

    private void ensureProject(String code, String name, Long soId, BigDecimal budget, String status, String m1, String m2, String m3) {
        if (projectRepo.findAll().stream().noneMatch(p -> code.equals(p.getProjectCode()))) {
            OrderProject p = new OrderProject();
            p.setProjectCode(code);
            p.setProjectName(name);
            p.setSalesOrderId(soId);
            p.setBudgetAmount(budget);
            p.setStatus(status);
            p.getMilestones().add(new ProjectMilestone(p, 1, "Order Confirmation", "SALES_MANAGER", m1));
            p.getMilestones().add(new ProjectMilestone(p, 2, "Material Procurement", "PROCUREMENT_OFFICER", m2));
            p.getMilestones().add(new ProjectMilestone(p, 3, "Production Start", "PRODUCTION_MANAGER", m3));
            p.getMilestones().add(new ProjectMilestone(p, 4, "Production Completion", "PRODUCTION_MANAGER", "PENDING"));
            p.getMilestones().add(new ProjectMilestone(p, 5, "Final Inspection", "QUALITY_INSPECTOR", "PENDING"));
            p.getMilestones().add(new ProjectMilestone(p, 6, "Export Shipment", "WAREHOUSE_OFFICER", "PENDING"));
            projectRepo.save(p);
        }
    }

    private MachineAsset ensureMachineAsset(String code, String name, String line, int interval, int currHrs, String status) {
        return assetRepo.findAll().stream().filter(a -> code.equals(a.getAssetCode())).findFirst()
                .orElseGet(() -> {
                    MachineAsset a = new MachineAsset(code, name, line, interval, currHrs, 0);
                    a.setStatus(status);
                    return assetRepo.save(a);
                });
    }

    private void ensureMaintOrder(String woNo, Long assetId, String type, String desc, BigDecimal down, BigDecimal parts, BigDecimal labor, String status) {
        if (maintOrderRepo.findAll().stream().noneMatch(w -> woNo.equals(w.getWorkOrderNumber()))) {
            MaintenanceOrder wo = new MaintenanceOrder();
            wo.setWorkOrderNumber(woNo);
            wo.setAssetId(assetId);
            wo.setOrderType(type);
            wo.setDescription(desc);
            wo.setDowntimeHours(down);
            wo.setSparePartsCost(parts);
            wo.setLaborCost(labor);
            wo.setStatus(status);
            maintOrderRepo.save(wo);
        }
    }

    private PackingList ensurePackingList(String pklNo, Long soId, int garments, int cartons, BigDecimal gross, BigDecimal net, BigDecimal cbm) {
        Optional<PackingList> existing = packingListRepo.findAll().stream().filter(p -> pklNo.equals(p.getPackingListNumber())).findFirst();
        if (existing.isPresent()) return existing.get();
        PackingList pl = new PackingList();
        pl.setPackingListNumber(pklNo);
        pl.setSalesOrderId(soId);
        pl.setTotalGarments(garments);
        pl.setCartonCount(cartons);
        pl.setGrossWeightKg(gross);
        pl.setNetWeightKg(net);
        pl.setVolumeCbm(cbm);
        return packingListRepo.save(pl);
    }

    private void ensureBookedShipment(String shpNo, Long soId, Long pklId, String container, String vessel, String port, LocalDate plannedDate) {
        if (shipmentRepo.findAll().stream().noneMatch(s -> shpNo.equals(s.getShipmentNumber()))) {
            Shipment s = new Shipment();
            s.setShipmentNumber(shpNo);
            s.setSalesOrderId(soId);
            s.setPackingListId(pklId);
            s.setIncoterm("FOB Colombo");
            s.setContainerNumber(container);
            s.setVesselOrFlight(vessel);
            s.setDestinationPort(port);
            s.setPlannedDispatchDate(plannedDate);
            s.setStatus("BOOKED");
            shipmentRepo.save(s);
        }
    }

    private void ensureTicket(String tktNo, String module, String priority, String title, String desc, String reportedBy, String status) {
        if (ticketRepo.findAll().stream().noneMatch(t -> tktNo.equals(t.getTicketNumber()))) {
            SupportTicket t = new SupportTicket();
            t.setTicketNumber(tktNo);
            t.setModuleName(module);
            t.setPriority(priority);
            t.setTitle(title);
            t.setDescription(desc);
            t.setReportedBy(reportedBy);
            t.setStatus(status);
            ticketRepo.save(t);
        }
    }

    private Customer findCust(List<Customer> list, String code, Customer fallback) {
        return list.stream().filter(c -> code.equals(c.getCustomerCode())).findFirst().orElse(fallback);
    }

    private ProductStyle findStyle(List<ProductStyle> list, String code, ProductStyle fallback) {
        return list.stream().filter(s -> code.equals(s.getStyleCode())).findFirst().orElse(fallback);
    }

    /* ================================================================
       HELPER: create a SalesOrder with a single line
       ================================================================ */
    private SalesOrder createSalesOrder(String orderNumber, Long customerId, String customerPo,
                                        LocalDate orderDate, LocalDate requiredDate,
                                        String currency, String status, Long styleId,
                                        String sizeCode, String colorName,
                                        BigDecimal qty, BigDecimal unitPrice, BigDecimal total) {
        SalesOrder so = new SalesOrder();
        so.setOrderNumber(orderNumber);
        so.setCustomerId(customerId);
        so.setCustomerPoNumber(customerPo);
        so.setOrderDate(orderDate);
        so.setRequiredDeliveryDate(requiredDate);
        so.setCurrencyCode(currency);
        so.setStatus(status);
        so.setTotalAmount(total);
        SalesOrderLine line = new SalesOrderLine();
        line.setSalesOrder(so);
        line.setProductStyleId(styleId);
        line.setSizeCode(sizeCode);
        line.setColorName(colorName);
        line.setQuantity(qty);
        line.setUnitPrice(unitPrice);
        line.setLineTotal(total);
        so.getLines().add(line);
        return so;
    }
}
// common update on 2023-06-13
// common update on 2024-07-09
// common update on 2024-07-10
// common update on 2023-03-29
// common update on 2023-08-21
// common update on 2024-06-13
// common update on 2024-07-15
