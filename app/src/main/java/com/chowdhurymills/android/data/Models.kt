package com.chowdhurymills.android.data

import kotlinx.serialization.Serializable

@Serializable
data class Staff(
    val staffId: String = "",
    val staffName: String = "",
    val staffType: String = "",
    val accountName: String = "",
    val permissions: List<String> = emptyList(),
)

@Serializable
data class MeResponse(val staff: Staff? = null)

@Serializable
data class LoginRequest(
    val staffId: String,
    val password: String,
    val staffType: String,
)

@Serializable
data class LoginResponse(
    val ok: Boolean = false,
    val redirect: String? = null,
    val error: String? = null,
)

@Serializable
data class ErrorResponse(val error: String? = null)

@Serializable
data class Account(
    val id: Long = 0,
    val name: String = "",
    val phone: String = "",
    val details: String = "",
)

@Serializable
data class DirectoryResponse(val accounts: List<Account> = emptyList())

@Serializable
data class NamesResponse(val names: List<String> = emptyList())

@Serializable
data class LedgerRow(
    val date: String = "",
    val quantity: String = "",
    val amount: Double = 0.0,
)

@Serializable
data class LedgerResponse(
    val accountName: String = "",
    val total: Double = 0.0,
    val credit: Double? = null,
    val debit: Double? = null,
    val ranged: Boolean = false,
    val from: String? = null,
    val to: String? = null,
    val rows: List<LedgerRow> = emptyList(),
    val missing: Boolean = false,
)

@Serializable
data class DayRow(
    val id: Long = 0,
    val accountName: String = "",
    val quantity: String = "",
    val amount: Double = 0.0,
)

@Serializable
data class DayResponse(
    val date: String = "",
    val rows: List<DayRow> = emptyList(),
)

@Serializable
data class OutstandingRow(
    val id: Long = 0,
    val name: String = "",
    val outstanding: Double = 0.0,
)

@Serializable
data class OutstandingResponse(
    val date: String = "",
    val credit: Boolean = false,
    val rows: List<OutstandingRow> = emptyList(),
)

@Serializable
data class PostingLine(
    val name: String,
    val quantity: String,
    val amount: Double,
    val side: String,
)

@Serializable
data class PostingRequest(
    val date: String,
    val lines: List<PostingLine>,
)

@Serializable
data class PostingResponse(
    val saved: Int = 0,
    val skipped: List<String> = emptyList(),
    val error: String? = null,
)

@Serializable
data class CreateAccountRequest(
    val name: String,
    val phone: String = "",
    val details: String = "",
)

@Serializable
data class CreateAccountResponse(
    val id: Long? = null,
    val name: String? = null,
    val error: String? = null,
)

@Serializable
data class UpdateTransactionRequest(
    val id: Long,
    val quantity: String,
    val amount: Double,
)

@Serializable
data class DeleteTransactionRequest(val id: Long)

@Serializable
data class OkResponse(val ok: Boolean = false)

data class DeskCard(
    val key: String,
    val route: String,
    val kicker: String,
    val title: String,
    val copy: String,
)

object MillCatalog {
    val deskCards = listOf(
        DeskCard(
            key = "posting",
            route = "posting",
            kicker = "Posting",
            title = "Daily posting",
            copy = "The full chart: named product lines, then open search lines through the last pair.",
        ),
        DeskCard(
            key = "day",
            route = "day",
            kicker = "Review",
            title = "Check a date",
            copy = "See that day’s receipts and payments, then update a line or delete it.",
        ),
        DeskCard(
            key = "print",
            route = "print",
            kicker = "Sheet",
            title = "Print a date",
            copy = "The same day’s lines, laid out for paper, without update or delete.",
        ),
        DeskCard(
            key = "directory",
            route = "directory",
            kicker = "Book",
            title = "Account directory",
            copy = "Every account name, phone, and place from the mill book.",
        ),
        DeskCard(
            key = "ledger",
            route = "ledger",
            kicker = "Ledger",
            title = "Account details",
            copy = "Search a name and read receipts, payments, and the outstanding balance.",
        ),
        DeskCard(
            key = "range",
            route = "range",
            kicker = "Range",
            title = "Between dates",
            copy = "One account’s receipts, payments, and outstanding from a start date to an end date.",
        ),
        DeskCard(
            key = "balances",
            route = "balances",
            kicker = "Balances",
            title = "Outstanding to a date",
            copy = "Every account that has a posting on or before the closing date.",
        ),
        DeskCard(
            key = "credit",
            route = "credit",
            kicker = "Credit",
            title = "Credit accounts",
            copy = "The same closing date, limited to accounts whose outstanding is below zero.",
        ),
        DeskCard(
            key = "create",
            route = "create",
            kicker = "Book",
            title = "Create account",
            copy = "Add a name, phone, and place to the account book.",
        ),
        DeskCard(
            key = "own_ledger",
            route = "own_ledger",
            kicker = "Ledger",
            title = "Show account details",
            copy = "See every posting on your account and the total still outstanding.",
        ),
        // Shop — matches web/lib/permissions.js + deskLinks.js on branch server
        DeskCard(
            key = "place_order",
            route = "place_order",
            kicker = "Sales",
            title = "Place order",
            copy = "An SR places an order under their market. It waits for approval.",
        ),
        DeskCard(
            key = "approve_orders",
            route = "approve_orders",
            kicker = "Sales",
            title = "Approve orders",
            copy = "Approve a waiting order into a final sale, or reject it.",
        ),
        DeskCard(
            key = "final_sales",
            route = "final_sales",
            kicker = "Sales",
            title = "Final sales",
            copy = "Approved sales with quantities, rates, and returns already taken.",
        ),
        DeskCard(
            key = "sales_report",
            route = "sales_report",
            kicker = "Sales",
            title = "Sales report",
            copy = "Sales by SR, market, product, and category between two dates.",
        ),
        DeskCard(
            key = "commission",
            route = "commission",
            kicker = "Sales",
            title = "Category commission",
            copy = "Each category pays a percent of the sale, or a taka amount per carton.",
        ),
        DeskCard(
            key = "purchase",
            route = "purchase",
            kicker = "Purchase",
            title = "Purchase entry",
            copy = "Record a purchase. The quantity is added to stock.",
        ),
        DeskCard(
            key = "purchase_report",
            route = "purchases",
            kicker = "Purchase",
            title = "Purchase report",
            copy = "Purchases already saved, with supplier, lines, and total.",
        ),
        DeskCard(
            key = "supplier_ledger",
            route = "suppliers",
            kicker = "Purchase",
            title = "Supplier ledger",
            copy = "Goods bought from each supplier and the cash already paid.",
        ),
        DeskCard(
            key = "stock",
            route = "stock",
            kicker = "Stock",
            title = "Stock",
            copy = "Opening, production, total, sales after returns, and closing for a date.",
        ),
        DeskCard(
            key = "stock_current",
            route = "stock_current",
            kicker = "Stock",
            title = "Current stock",
            copy = "How much of each product is in stock right now.",
        ),
        DeskCard(
            key = "stock_category",
            route = "stock_category",
            kicker = "Stock",
            title = "Category wise stock",
            copy = "On one date, each product’s quantity and its purchase and sales value.",
        ),
        DeskCard(
            key = "customer_ledger",
            route = "customer_ledger",
            kicker = "Reports",
            title = "Customer ledger",
            copy = "Each customer’s credit and the old dues already paid.",
        ),
        DeskCard(
            key = "sr_due",
            route = "sr_due",
            kicker = "Reports",
            title = "SR due",
            copy = "What each SR’s customers still owe, by market.",
        ),
    )

    val adminOnlyStaff = DeskCard(
        key = "staff",
        route = "staff",
        kicker = "People",
        title = "Staff",
        copy = "Add a staff member, set the ID and password, and choose what that role can open — on the web desk for now.",
    )

    val settingsPermissionKeys = setOf(
        "settings_company", "settings_product", "settings_supplier", "settings_category",
        "settings_unit", "settings_customer", "settings_market", "settings_driver",
        "settings_transport", "settings_user", "settings_backup",
    )

    val actionPermissionKeys = setOf(
        "edit_own_order", "change_commission", "change_order_rate",
        "edit_sale_commission", "see_order_stock", "pay_supplier",
    )

    // Matches web/lib/rows.js named pairs, then open search pairs.
    val namedPostingPairs = listOf(
        "Chaka Mustard Oil" to "Mustard",
        "Tin" to "Chaka Mustard Oil",
        "Khol" to "Khol",
        "Bosta" to "Bosta",
        "Pet Bottle" to "Chowdhury Mills",
        "Soyabin" to "Pet Bottle",
        "Nitol Vegitable" to "Office",
        "Koyel" to "Salary",
        "Fresh Soyabin" to "Koyel",
        "Fresh Milk" to "Transport",
        "Fresh Tea" to "",
        "Fresh Suger" to "",
        "Fresh Ata" to "",
        "Fresh Water" to "",
    )

    fun allows(staff: Staff?, key: String): Boolean {
        if (staff == null) return false
        if (staff.staffType == "Admin") return true
        return staff.permissions.contains(key)
    }

    fun homeRoute(staff: Staff?): String {
        if (staff == null) return "login"
        if (staff.staffType == "Admin") return "home"
        val perms = staff.permissions.ifEmpty {
            when (staff.staffType) {
                "Manager" -> listOf("posting", "day", "print", "directory")
                "SR" -> listOf("own_ledger")
                else -> emptyList()
            }
        }
        return if (perms.any { it != "own_ledger" }) "home" else "home"
    }

    fun cardsFor(staff: Staff): List<DeskCard> {
        val cards = deskCards.filter { allows(staff, it.key) }
            .filterNot { it.key == "own_ledger" && staff.accountName.isBlank() }
        return if (staff.staffType == "Admin") {
            cards.filter { it.key != "own_ledger" } + adminOnlyStaff
        } else {
            cards
        }
    }

    /** Settings (+ staff editing) stay on the web desk for this phone build. */
    fun hasWebOnlyPermissions(staff: Staff): Boolean {
        if (staff.staffType == "Admin") return true
        return staff.permissions.any { it in settingsPermissionKeys }
    }

    private val phonePermissionKeys = deskCards.map { it.key }.toSet()

    fun phoneCardsFor(staff: Staff): List<DeskCard> = cardsFor(staff)

    /** Open search pairs after the named chart — matches web/lib/rows.js (30 blanks → 88 lines). */
    const val openPostingPairs = 30
}
