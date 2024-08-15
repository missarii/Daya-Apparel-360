export interface ApiEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  errorCode?: string;
}

export interface ErpUser {
  id: number;
  username: string;
  fullName: string;
  email: string;
  roleCode: string;
  departmentCode: string;
  active: boolean;
}

export interface Customer {
  id: number;
  customerCode: string;
  customerName: string;
  country: string;
  currencyCode: string;
  paymentTerms: string;
  contactName: string;
  contactEmail: string;
  shippingAddress: string;
  status: string;
}

export interface ProductStyle {
  id: number;
  styleCode: string;
  styleName: string;
  category: string;
  standardSam: number;
  targetFobPrice: number;
}

export interface Quotation {
  id: number;
  quoteNumber: string;
  customerId: number;
  productStyleId: number;
  quantity: number;
  quotedUnitPrice: number;
  validUntil: string;
  status: string;
}

export interface SalesOrderLine {
  id: number;
  productStyleId: number;
  sizeCode: string;
  colorName: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface SalesOrder {
  id: number;
  orderNumber: string;
  customerId: number;
  customerPoNumber: string;
  orderDate: string;
  requiredDeliveryDate: string;
  currencyCode: string;
  status: string;
  totalAmount: number;
  cancellationReason?: string;
  lines: SalesOrderLine[];
}

export interface Item {
  id: number;
  itemCode: string;
  itemName: string;
  itemType: string;
  uom: string;
  standardCost: number;
  reorderLevel: number;
}

export interface InventoryBalance {
  id: number;
  warehouseId: number;
  itemId: number;
  onHandQty: number;
  reservedQty: number;
  availableQty: number;
  avgUnitCost: number;
}

export interface MaterialBatch {
  id: number;
  batchNumber: string;
  barcode: string;
  itemId: number;
  warehouseId: number;
  binLocation: string;
  qtyReceived: number;
  qtyRemaining: number;
  receivedAt: string;
}

export interface StockMovement {
  id: number;
  warehouseId: number;
  itemId: number;
  movementType: string;
  quantityDelta: number;
  unitCost: number;
  referenceType: string;
  referenceNumber: string;
  notes: string;
  createdBy: string;
  createdAt: string;
}

export interface Supplier {
  id: number;
  supplierCode: string;
  supplierName: string;
  country: string;
  leadTimeDays: number;
  status: string;
}

export interface PurchaseRequisition {
  id: number;
  reqNumber: string;
  salesOrderId: number;
  itemId: number;
  requiredQty: number;
  availableQtySnapshot: number;
  shortageQty: number;
  status: string;
  createdAt: string;
}

export interface PurchaseOrder {
  id: number;
  poNumber: string;
  supplierId: number;
  requisitionId?: number;
  itemId: number;
  orderedQty: number;
  receivedQty: number;
  unitPrice: number;
  totalAmount: number;
  expectedDeliveryDate: string;
  status: string;
}

export interface ProductionOperation {
  id: number;
  sequenceNo: number;
  operationCode: string;
  operationName: string;
  plannedQty: number;
  completedQty: number;
  rejectedQty: number;
  status: string;
}

export interface ProductionOrder {
  id: number;
  prodOrderNumber: string;
  salesOrderId: number;
  productStyleId: number;
  productionLine: string;
  plannedQty: number;
  completedQty: number;
  plannedStartDate: string;
  plannedEndDate: string;
  status: string;
  materialOverride: boolean;
  operations: ProductionOperation[];
}

export interface QualityInspection {
  id: number;
  inspectionNumber: string;
  salesOrderId: number;
  productionOrderId: number;
  productionLine: string;
  stage: string;
  inspectorName: string;
  inspectedQty: number;
  defectiveQty: number;
  defectRatePct: number;
  defectCategory: string;
  result: string;
  notes: string;
  inspectedAt: string;
}

export interface NcrRecord {
  id: number;
  ncrNumber: string;
  inspectionId: number;
  productionOrderId: number;
  productionLine: string;
  severity: string;
  issueDescription: string;
  rootCause?: string;
  correctiveAction?: string;
  preventiveAction?: string;
  status: string;
  createdAt: string;
}

export interface OrderCosting {
  id: number;
  salesOrderId: number;
  orderNumber: string;
  goodProducedQty: number;
  fabricCost: number;
  accessoriesCost: number;
  laborCost: number;
  overheadCost: number;
  packagingCost: number;
  exportCost: number;
  totalCost: number;
  costPerGarment: number;
  salesRevenue: number;
  grossProfit: number;
  grossMarginPct: number;
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  invoiceType: string;
  salesOrderId?: number;
  purchaseOrderId?: number;
  partyName: string;
  invoiceDate: string;
  dueDate: string;
  totalAmount: number;
  paidAmount: number;
  status: string;
}

export interface Account {
  id: number;
  accountCode: string;
  accountName: string;
  accountType: string;
  balance: number;
}

export interface ProjectMilestone {
  id: number;
  sequenceNo: number;
  milestoneName: string;
  ownerRole: string;
  status: string;
}

export interface OrderProject {
  id: number;
  projectCode: string;
  projectName: string;
  salesOrderId: number;
  budgetAmount: number;
  actualCostAmount: number;
  status: string;
  milestones: ProjectMilestone[];
}

export interface MachineAsset {
  id: number;
  assetCode: string;
  assetName: string;
  productionLine: string;
  pmIntervalHours: number;
  currentOperatingHours: number;
  lastPmHours: number;
  nextPmHours: number;
  status: string;
}

export interface MaintenanceOrder {
  id: number;
  workOrderNumber: string;
  assetId: number;
  orderType: string;
  description: string;
  downtimeHours: number;
  sparePartsCost: number;
  laborCost: number;
  status: string;
  createdAt: string;
}

export interface PackingList {
  id: number;
  packingListNumber: string;
  salesOrderId: number;
  totalGarments: number;
  cartonCount: number;
  grossWeightKg: number;
  netWeightKg: number;
  volumeCbm: number;
  packedDate: string;
}

export interface Shipment {
  id: number;
  shipmentNumber: string;
  salesOrderId: number;
  packingListId?: number;
  incoterm: string;
  containerNumber: string;
  vesselOrFlight: string;
  destinationPort: string;
  plannedDispatchDate: string;
  actualDispatchDate?: string;
  onTime?: boolean;
  status: string;
}

export interface SupportTicket {
  id: number;
  ticketNumber: string;
  moduleName: string;
  priority: string;
  title: string;
  description: string;
  reportedBy: string;
  status: string;
  createdAt: string;
}

export interface ExecutiveDashboard {
  openOrders: number;
  totalOrders: number;
  productionOutputPct: number;
  defectRatePct: number;
  onTimeDeliveryPct: number;
  inventoryValuation: number;
  openShortageRequisitions: number;
  openNcrs: number;
  pmDueAssets: number;
  costedRevenue: number;
  costedGrossProfit: number;
  orderCostings: OrderCosting[];
  inspections: QualityInspection[];
}

export interface RoleDashboard {
  username: string;
  roleCode: string;
  workspaceTitle: string;
  workspaceSubtitle: string;
  allowedModules: string[];
  itemScopeTitle: string;
  roleItems: Item[];
  lowStockItems: Item[];
  roleMetrics: {
    activePipelineValue: number;
    draftOrdersCount: number;
    confirmedOrdersCount: number;
    activeCustomersCount: number;
    openQuotationsCount: number;
    openPrCount: number;
    pendingPoApprovalCount: number;
    awaitingReceiptPoCount: number;
    openPoCommitment: number;
    activeSuppliersCount: number;
    totalBatchCount: number;
    bookedShipmentsCount: number;
    inProgressProdCount: number;
    pmDueAssetsCount: number;
    arOutstanding: number;
    apOutstanding: number;
    openTicketsCount: number;
    lowStockCount: number;
  };
}

export interface Warehouse {
  id: number;
  warehouseCode: string;
  warehouseName: string;
  warehouseType: string;
}

export interface Payment {
  id: number;
  paymentNumber: string;
  invoiceId: number;
  amount: number;
  paymentMethod: string;
  referenceNo: string;
  paidAt: string;
}

export interface FiscalPeriod {
  id: number;
  periodCode: string;
  startDate: string;
  endDate: string;
  status: string;
}

export interface ReleaseRecord {
  id: number;
  version: string;
  environment: string;
  releaseNotes: string;
  status: string;
  releasedDate: string;
}

export interface OrganizationOverview {
  companies: { id: number; companyCode: string; companyName: string; baseCurrency: string; country: string }[];
  factories: { id: number; factoryCode: string; factoryName: string; location: string; dailyCapacityUnits: number }[];
  departments: { id: number; departmentCode: string; departmentName: string }[];
  fiscalPeriods: FiscalPeriod[];
  settings: { id: number; settingKey: string; settingValue: string; description: string }[];
}
// frontend update on 2024-08-13
// frontend update on 2024-07-15
// frontend update on 2024-08-15
