package com.chowdhurymills.android.data

import kotlinx.serialization.Serializable

@Serializable
data class AdminHomeResponse(
    val today: String = "",
    val yesterday: String = "",
    val week: String = "",
    val month: String = "",
    val year: String = "",
    val trips: List<AdminTrip> = emptyList(),
    val markets: List<AdminMarketSale> = emptyList(),
    val marketTotal: Double = 0.0,
    val yesterdaySales: Int = 0,
    val open: List<AdminOpenSale> = emptyList(),
    val pending: List<AdminPendingOrder> = emptyList(),
    val categories: List<AdminCategorySale> = emptyList(),
)

@Serializable
data class AdminTrip(
    val id: Long = 0,
    val staffName: String = "",
    val market: String = "",
    val driver: String = "",
    val transport: String = "",
)

@Serializable
data class AdminMarketSale(val market: String = "", val total: Double = 0.0)

@Serializable
data class AdminOpenSale(
    val id: Long = 0,
    val market: String = "",
    val staffName: String = "",
    val after: Double = 0.0,
    val left: Double = 0.0,
)

@Serializable
data class AdminPendingOrder(
    val id: Long = 0,
    val date: String = "",
    val staffName: String = "",
    val market: String = "",
)

@Serializable
data class AdminCategorySale(
    val category: String = "",
    val weekQty: Double = 0.0,
    val weekAmount: Double = 0.0,
    val monthQty: Double = 0.0,
    val monthAmount: Double = 0.0,
    val yearQty: Double = 0.0,
    val yearAmount: Double = 0.0,
)

@Serializable
data class CatalogResponse(
    val products: List<CatalogProduct> = emptyList(),
    val suppliers: List<String> = emptyList(),
)

@Serializable
data class CatalogProduct(
    val id: Long = 0,
    val name: String = "",
    val price: Double = 0.0,
    val supplierPrice: Double = 0.0,
    val stock: Double? = null,
    val packSize: Double = 0.0,
    val srCanChangeRate: Boolean = false,
    val unit: String = "",
    val category: String = "",
)

@Serializable
data class OrderSheetResponse(
    val markets: List<IdName> = emptyList(),
    val drivers: List<IdName> = emptyList(),
    val transports: List<TransportOption> = emptyList(),
    val reps: List<StaffOption> = emptyList(),
)

@Serializable
data class IdName(val id: Long = 0, val name: String = "")

@Serializable
data class TransportOption(val id: Long = 0, val number: String = "")

@Serializable
data class StaffOption(val id: String = "", val name: String = "")

@Serializable
data class OrdersResponse(
    val orders: List<ShopOrder> = emptyList(),
    val canChangeRate: Boolean = false,
    val drivers: List<IdName> = emptyList(),
    val transports: List<TransportOption> = emptyList(),
    val reps: List<StaffOption> = emptyList(),
    val markets: List<IdName> = emptyList(),
)

@Serializable
data class ShopOrder(
    val id: Long = 0,
    val staffId: String = "",
    val staffName: String = "",
    val customer: String = "",
    val market: String = "",
    val marketId: Long? = null,
    val driver: String = "",
    val driverId: Long? = null,
    val transport: String = "",
    val transportId: Long? = null,
    val date: String = "",
    val status: String = "",
    val lines: List<ShopOrderLine> = emptyList(),
)

@Serializable
data class ShopOrderLine(
    val productId: Long = 0,
    val name: String = "",
    val category: String = "",
    val quantity: Double = 0.0,
    val price: Double = 0.0,
)

@Serializable
data class PlaceOrderRequest(
    val date: String,
    val marketId: Long,
    val staffId: String? = null,
    val lines: List<OrderLineRequest>,
)

@Serializable
data class OrderLineRequest(
    val productId: Long,
    val quantity: Double,
    val price: Double,
)

@Serializable
data class PlaceOrderResponse(
    val id: Long = 0,
    val notes: List<String> = emptyList(),
    val error: String? = null,
)

@Serializable
data class ApproveOrderRequest(
    val id: Long,
    val action: String,
    val driverId: Long? = null,
    val transportId: Long? = null,
    val lines: List<OrderLineRequest>? = null,
)

@Serializable
data class ApproveOrderResponse(val id: Long = 0, val ok: Boolean = false, val error: String? = null)

@Serializable
data class CurrentStockResponse(val products: List<StockProduct> = emptyList())

@Serializable
data class DayStockResponse(val date: String = "", val products: List<DayStockProduct> = emptyList())

@Serializable
data class CategoryStockResponse(val date: String = "", val products: List<CategoryStockProduct> = emptyList())

@Serializable
data class StockProduct(
    val id: Long = 0,
    val name: String = "",
    val category: String = "",
    val unit: String = "",
    val stock: Double = 0.0,
    val packSize: Double = 0.0,
    val cartons: Double = 0.0,
    val loose: Double = 0.0,
)

@Serializable
data class DayStockProduct(
    val id: Long = 0,
    val name: String = "",
    val category: String = "",
    val unit: String = "",
    val opening: Double = 0.0,
    val production: Double = 0.0,
    val purchased: Double = 0.0,
    val total: Double = 0.0,
    val sales: Double = 0.0,
    val closing: Double = 0.0,
    val packSize: Double = 0.0,
    val cartons: Double = 0.0,
    val loose: Double = 0.0,
    val comment: String = "",
    val stock: Double = 0.0,
    val alert: Double = 0.0,
    val low: Boolean = false,
)

@Serializable
data class CategoryStockProduct(
    val id: Long = 0,
    val name: String = "",
    val category: String = "",
    val unit: String = "",
    val quantity: Double = 0.0,
    val purchaseRate: Double = 0.0,
    val salesRate: Double = 0.0,
    val purchaseValue: Double = 0.0,
    val salesValue: Double = 0.0,
    val cartons: Double = 0.0,
    val loose: Double = 0.0,
)

@Serializable
data class SalesListResponse(
    val sales: List<ShopSale> = emptyList(),
    val people: List<StaffOption> = emptyList(),
    val markets: List<String> = emptyList(),
    val canEditCommission: Boolean = false,
)

@Serializable
data class ShopSale(
    val id: Long = 0,
    val staffId: String = "",
    val staffName: String = "",
    val customer: String = "",
    val date: String = "",
    val status: String = "",
    val commissionOverride: Double? = null,
    val lines: List<ShopSaleLine> = emptyList(),
)

@Serializable
data class ShopSaleLine(
    val lineId: Long = 0,
    val productId: Long = 0,
    val name: String = "",
    val category: String = "",
    val quantity: Double = 0.0,
    val returned: Double = 0.0,
    val price: Double = 0.0,
    val commissionRate: Double = 0.0,
    val commissionKind: String = "percent",
    val commissionOverride: Double? = null,
    val packSize: Double = 0.0,
)

@Serializable
data class SalesReportResponse(
    val from: String = "",
    val to: String = "",
    val rows: List<SalesReportRow> = emptyList(),
    val reps: List<StaffOption> = emptyList(),
    val markets: List<String> = emptyList(),
    val products: List<IdName> = emptyList(),
    val categories: List<IdName> = emptyList(),
)

@Serializable
data class SalesReportRow(
    val sr: String = "",
    val market: String = "",
    val product: String = "",
    val category: String = "",
    val quantity: Double = 0.0,
    val amount: Double = 0.0,
    val measure: Double = 0.0,
    val measureUnit: String = "",
)

@Serializable
data class PurchasesResponse(
    val purchases: List<ShopPurchase> = emptyList(),
    val suppliers: List<IdName> = emptyList(),
    val products: List<IdName> = emptyList(),
)

@Serializable
data class ShopPurchase(
    val id: Long = 0,
    val date: String = "",
    val supplier: String = "",
    val lines: List<ShopPurchaseLine> = emptyList(),
)

@Serializable
data class ShopPurchaseLine(
    val productId: Long = 0,
    val name: String = "",
    val quantity: Double = 0.0,
    val price: Double = 0.0,
)

@Serializable
data class CreatePurchaseRequest(
    val date: String,
    val supplier: String,
    val lines: List<OrderLineRequest>,
)

@Serializable
data class CreatePurchaseResponse(val id: Long = 0, val error: String? = null)

@Serializable
data class CommissionResponse(
    val canChange: Boolean = false,
    val categories: List<CommissionCategory> = emptyList(),
)

@Serializable
data class CommissionCategory(
    val id: Long = 0,
    val name: String = "",
    val rate: Double = 0.0,
    val kind: String = "percent",
)

@Serializable
data class SuppliersResponse(
    val canPay: Boolean = false,
    val suppliers: List<SupplierBalance> = emptyList(),
    val statement: SupplierStatement? = null,
)

@Serializable
data class SupplierBalance(
    val id: Long = 0,
    val name: String = "",
    val purchased: Double = 0.0,
    val paid: Double = 0.0,
    val due: Double = 0.0,
)

@Serializable
data class SupplierStatement(
    val supplierId: Long = 0,
    val from: String = "",
    val to: String = "",
    val opening: Double = 0.0,
    val openingKind: String = "",
    val closing: Double = 0.0,
    val closingKind: String = "",
    val rows: List<SupplierStatementRow> = emptyList(),
)

@Serializable
data class SupplierStatementRow(
    val id: String = "",
    val date: String = "",
    val detail: String = "",
    val purchase: Double = 0.0,
    val payment: Double = 0.0,
    val balance: Double = 0.0,
    val kind: String = "",
)

@Serializable
data class SupplierPayRequest(
    val supplierId: Long,
    val date: String,
    val amount: Double,
    val note: String = "",
)

@Serializable
data class CustomersDueResponse(
    val customers: List<CustomerDue> = emptyList(),
    val total: Double = 0.0,
)

@Serializable
data class CustomerDue(
    val id: Long = 0,
    val name: String = "",
    val phone: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val due: Double = 0.0,
)

@Serializable
data class CustomerLedgerResponse(
    val customer: CustomerDue = CustomerDue(),
    val lines: List<CustomerLedgerLine> = emptyList(),
    val due: Double = 0.0,
)

@Serializable
data class CustomerLedgerLine(
    val id: String = "",
    val kind: String = "",
    val amount: Double = 0.0,
    val saleId: Long = 0,
    val date: String = "",
    val market: String = "",
    val balance: Double = 0.0,
)

@Serializable
data class SrDueResponse(
    val reps: List<SrDueRep> = emptyList(),
    val total: Double = 0.0,
)

@Serializable
data class SrDueRep(
    val id: String = "",
    val name: String = "",
    val total: Double = 0.0,
    val markets: List<SrDueMarket> = emptyList(),
)

@Serializable
data class SrDueMarket(
    val name: String = "",
    val total: Double = 0.0,
    val customers: List<SrDueCustomer> = emptyList(),
)

@Serializable
data class SrDueCustomer(
    val id: Long = 0,
    val name: String = "",
    val due: Double = 0.0,
)
