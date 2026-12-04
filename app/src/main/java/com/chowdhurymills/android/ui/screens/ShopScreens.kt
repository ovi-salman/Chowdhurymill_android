package com.chowdhurymills.android.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chowdhurymills.android.data.AdminHomeResponse
import com.chowdhurymills.android.data.ApiResult
import com.chowdhurymills.android.data.CatalogProduct
import com.chowdhurymills.android.data.CreatePurchaseRequest
import com.chowdhurymills.android.data.IdName
import com.chowdhurymills.android.data.MillApi
import com.chowdhurymills.android.data.MillCatalog
import com.chowdhurymills.android.data.OrderLineRequest
import com.chowdhurymills.android.data.PlaceOrderRequest
import com.chowdhurymills.android.data.ApproveOrderRequest
import com.chowdhurymills.android.data.ShopOrder
import com.chowdhurymills.android.data.Staff
import com.chowdhurymills.android.data.StaffOption
import com.chowdhurymills.android.data.SupplierPayRequest
import com.chowdhurymills.android.data.TransportOption
import com.chowdhurymills.android.ui.components.AlertBanner
import com.chowdhurymills.android.ui.components.LoadingBox
import com.chowdhurymills.android.ui.components.MillScaffold
import com.chowdhurymills.android.ui.components.MillTextField
import com.chowdhurymills.android.ui.components.NoteBanner
import com.chowdhurymills.android.ui.components.PrimaryButton
import com.chowdhurymills.android.ui.components.QuietButton
import com.chowdhurymills.android.ui.components.TableHeader
import com.chowdhurymills.android.ui.components.formatAmount
import com.chowdhurymills.android.ui.navigation.navItemsFor
import com.chowdhurymills.android.ui.theme.Card
import com.chowdhurymills.android.ui.theme.Line
import com.chowdhurymills.android.ui.theme.Muted
import com.chowdhurymills.android.ui.theme.Olive
import kotlinx.coroutines.launch
import java.time.LocalDate
import androidx.compose.foundation.background

@Composable
fun AdminHomeSummary(api: MillApi) {
    var home by remember { mutableStateOf<AdminHomeResponse?>(null) }
    var error by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        when (val result = api.adminHome()) {
            is ApiResult.Ok -> home = result.value
            is ApiResult.Err -> error = result.message
        }
    }
    if (error.isNotBlank()) AlertBanner(error)
    val summary = home ?: return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("TODAY · ${summary.today}", style = MaterialTheme.typography.labelMedium, color = Olive)
        Text(
            "Market sales ${formatAmount(summary.marketTotal)} · Pending orders ${summary.pending.size} · Open yesterday ${summary.open.size}",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (summary.pending.isNotEmpty()) {
            NoteBanner(
                "Waiting: " + summary.pending.take(5).joinToString { "#${it.id} ${it.staffName} · ${it.market}" },
            )
        }
        if (summary.open.isNotEmpty()) {
            NoteBanner(
                "Unfinished yesterday: " + summary.open.take(5).joinToString { "#${it.id} ${it.market} left ${formatAmount(it.left)}" },
            )
        }
        if (summary.trips.isNotEmpty()) {
            Text("Trips today", style = MaterialTheme.typography.labelMedium, color = Muted)
            summary.trips.take(8).forEach { trip ->
                Text("#${trip.id} ${trip.staffName} · ${trip.market} · ${trip.driver} ${trip.transport}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
fun CurrentStockScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.StockProduct>()) }
    LaunchedEffect(Unit) {
        when (val result = api.currentStock()) {
            is ApiResult.Ok -> rows = result.value.products
            is ApiResult.Err -> error = result.message
        }
    }
    MillScaffold("Stock", "Current stock", "How much of each product is in stock right now.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        TableHeader("Product", "Category", "Stock", "Cartons")
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(row.name, Modifier.weight(1.4f), fontWeight = FontWeight.SemiBold)
                Text(row.category, Modifier.weight(1f), color = Muted)
                Text(formatAmount(row.stock), Modifier.weight(1f))
                Text(formatAmount(row.cartons), Modifier.weight(1f))
            }
        }
        if (rows.isEmpty() && error.isBlank()) NoteBanner("No products yet.")
    }
}

@Composable
fun DayStockScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var error by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.DayStockProduct>()) }
    val scope = rememberCoroutineScope()
    fun load() {
        scope.launch {
            error = ""
            when (val result = api.dayStock(date.trim())) {
                is ApiResult.Ok -> rows = result.value.products
                is ApiResult.Err -> { error = result.message; rows = emptyList() }
            }
        }
    }
    LaunchedEffect(Unit) { load() }
    MillScaffold("Stock", "Stock for a date", "Opening, production, purchases, sales, and closing.", navItemsFor(staff, onNavigate), onSignOut) {
        MillTextField(date, { date = it }, "Date (YYYY-MM-DD)")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Load stock", onClick = { load() })
        Spacer(Modifier.height(8.dp))
        AlertBanner(error)
        TableHeader("Product", "Open", "In", "Sales", "Close")
        rows.forEach { row ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(row.name, fontWeight = FontWeight.SemiBold)
                Text("${row.category} · low=${row.low}", color = Muted, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Open ${formatAmount(row.opening)} · Made/bought ${formatAmount(row.production + row.purchased)} · Sales ${formatAmount(row.sales)} · Close ${formatAmount(row.closing)}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
fun CategoryStockScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var error by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.CategoryStockProduct>()) }
    val scope = rememberCoroutineScope()
    fun load() {
        scope.launch {
            error = ""
            when (val result = api.categoryStock(date.trim())) {
                is ApiResult.Ok -> rows = result.value.products
                is ApiResult.Err -> { error = result.message; rows = emptyList() }
            }
        }
    }
    LaunchedEffect(Unit) { load() }
    MillScaffold("Stock", "Category wise stock", "Quantity and value on one date.", navItemsFor(staff, onNavigate), onSignOut) {
        MillTextField(date, { date = it }, "Date (YYYY-MM-DD)")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Load", onClick = { load() })
        Spacer(Modifier.height(8.dp))
        AlertBanner(error)
        rows.groupBy { it.category }.forEach { (category, products) ->
            Text(category.uppercase(), style = MaterialTheme.typography.labelMedium, color = Olive)
            Spacer(Modifier.height(4.dp))
            products.forEach { row ->
                Text(
                    "${row.name}: qty ${formatAmount(row.quantity)} · purchase ${formatAmount(row.purchaseValue)} · sales ${formatAmount(row.salesValue)}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceOrderScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    val desk = MillCatalog.allows(staff, "approve_orders")
    val hideStock = !MillCatalog.allows(staff, "see_order_stock") && staff.staffType != "Admin"
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var markets by remember { mutableStateOf(emptyList<IdName>()) }
    var reps by remember { mutableStateOf(emptyList<StaffOption>()) }
    var products by remember { mutableStateOf(emptyList<CatalogProduct>()) }
    var marketId by remember { mutableStateOf<Long?>(null) }
    var srId by remember { mutableStateOf(if (desk) "" else staff.staffId) }
    var marketOpen by remember { mutableStateOf(false) }
    var srOpen by remember { mutableStateOf(false) }
    var productOpen by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<CatalogProduct?>(null) }
    var qty by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val lines = remember { mutableStateListOf<OrderLineRequest>() }
    var lineNames by remember { mutableStateOf(mapOf<Long, String>()) }
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val canChangeAnyRate = MillCatalog.allows(staff, "change_order_rate")
    val canEditSelectedRate = selectedProduct?.let { it.srCanChangeRate || canChangeAnyRate } == true

    LaunchedEffect(Unit) {
        when (val catalog = api.shopCatalog(hideStock = hideStock)) {
            is ApiResult.Ok -> products = catalog.value.products
            is ApiResult.Err -> error = catalog.message
        }
    }
    // Keyed on srId so a newer SR selection cancels the previous sheet request.
    LaunchedEffect(srId) {
        when (val sheet = api.orderSheet(if (desk) srId.ifBlank { null } else null)) {
            is ApiResult.Ok -> {
                markets = sheet.value.markets
                reps = sheet.value.reps
                if (marketId != null && markets.none { it.id == marketId }) marketId = null
            }
            is ApiResult.Err -> error = sheet.message
        }
    }

    MillScaffold("Sales", "Place order", "Pick a market and products. The order waits for approval.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        NoteBanner(message)
        MillTextField(date, { date = it }, "Order date (YYYY-MM-DD)")
        Spacer(Modifier.height(8.dp))
        if (desk) {
            ExposedDropdownMenuBox(expanded = srOpen, onExpandedChange = { srOpen = it }) {
                OutlinedTextField(
                    value = reps.firstOrNull { it.id == srId }?.name ?: srId,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("SR") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(srOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = srOpen, onDismissRequest = { srOpen = false }) {
                    reps.forEach { rep ->
                        DropdownMenuItem(text = { Text(rep.name) }, onClick = { srId = rep.id; srOpen = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        ExposedDropdownMenuBox(expanded = marketOpen, onExpandedChange = { marketOpen = it }) {
            OutlinedTextField(
                value = markets.firstOrNull { it.id == marketId }?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Market") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(marketOpen) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = marketOpen, onDismissRequest = { marketOpen = false }) {
                markets.forEach { market ->
                    DropdownMenuItem(text = { Text(market.name) }, onClick = { marketId = market.id; marketOpen = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = productOpen, onExpandedChange = { productOpen = it }) {
            OutlinedTextField(
                value = selectedProduct?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Product") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(productOpen) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = productOpen, onDismissRequest = { productOpen = false }) {
                products.forEach { product ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                buildString {
                                    append(product.name)
                                    append(" · ")
                                    append(formatAmount(product.price))
                                    if (product.stock != null) append(" · stock ${formatAmount(product.stock)}")
                                },
                            )
                        },
                        onClick = {
                            selectedProduct = product
                            price = product.price.toString()
                            productOpen = false
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        MillTextField(qty, { qty = it }, "Quantity")
        Spacer(Modifier.height(8.dp))
        MillTextField(
            price,
            { if (canEditSelectedRate) price = it },
            if (canEditSelectedRate) "Rate" else "Rate (catalog)",
            readOnly = !canEditSelectedRate,
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = "Add line",
            onClick = {
                val product = selectedProduct
                val q = qty.toDoubleOrNull()
                val mayEditRate = product != null && (product.srCanChangeRate || canChangeAnyRate)
                val p = if (mayEditRate) price.toDoubleOrNull() else product?.price
                if (product == null || q == null || q <= 0 || p == null || p <= 0) {
                    error = "Choose a product, quantity, and rate."
                    return@PrimaryButton
                }
                lines.removeAll { it.productId == product.id }
                lines.add(OrderLineRequest(product.id, q, p))
                lineNames = lineNames + (product.id to product.name)
                qty = ""
                error = ""
            },
        )
        Spacer(Modifier.height(8.dp))
        lines.forEach { line ->
            Text(
                "${lineNames[line.productId] ?: line.productId}: ${formatAmount(line.quantity)} × ${formatAmount(line.price)}",
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = "Submit order",
            busy = busy,
            onClick = {
                scope.launch {
                    busy = true
                    error = ""
                    message = ""
                    val mid = marketId
                    if (mid == null || lines.isEmpty() || (desk && srId.isBlank())) {
                        error = "Choose the date, market, and at least one product."
                        busy = false
                        return@launch
                    }
                    val body = PlaceOrderRequest(
                        date = date.trim(),
                        marketId = mid,
                        staffId = if (desk) srId else null,
                        lines = lines.toList(),
                    )
                    when (val result = api.placeOrder(body)) {
                        is ApiResult.Ok -> {
                            message = "Order #${result.value.id} waiting for approval."
                            lines.clear()
                        }
                        is ApiResult.Err -> error = result.message
                    }
                    busy = false
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApproveOrdersScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var orders by remember { mutableStateOf(emptyList<ShopOrder>()) }
    var drivers by remember { mutableStateOf(emptyList<IdName>()) }
    var transports by remember { mutableStateOf(emptyList<TransportOption>()) }
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var driverId by remember { mutableStateOf<Long?>(null) }
    var transportId by remember { mutableStateOf<Long?>(null) }
    var driverOpen by remember { mutableStateOf(false) }
    var transportOpen by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    suspend fun reload() {
        when (val result = api.orders("pending")) {
            is ApiResult.Ok -> {
                orders = result.value.orders
                drivers = result.value.drivers
                transports = result.value.transports
            }
            is ApiResult.Err -> error = result.message
        }
    }
    LaunchedEffect(Unit) { reload() }

    MillScaffold("Sales", "Approve orders", "Approve a waiting order into a final sale, or reject it.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        NoteBanner(message)
        ExposedDropdownMenuBox(expanded = driverOpen, onExpandedChange = { driverOpen = it }) {
            OutlinedTextField(
                value = drivers.firstOrNull { it.id == driverId }?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Driver (for approve)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(driverOpen) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = driverOpen, onDismissRequest = { driverOpen = false }) {
                drivers.forEach { d ->
                    DropdownMenuItem(text = { Text(d.name) }, onClick = { driverId = d.id; driverOpen = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = transportOpen, onExpandedChange = { transportOpen = it }) {
            OutlinedTextField(
                value = transports.firstOrNull { it.id == transportId }?.number.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Transport (for approve)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(transportOpen) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = transportOpen, onDismissRequest = { transportOpen = false }) {
                transports.forEach { t ->
                    DropdownMenuItem(text = { Text(t.number) }, onClick = { transportId = t.id; transportOpen = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (orders.isEmpty()) NoteBanner("No pending orders.")
        orders.forEach { order ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Card)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("#${order.id} · ${order.date} · ${order.staffName}", fontWeight = FontWeight.SemiBold)
                Text(order.market.ifBlank { order.customer }, color = Muted)
                order.lines.forEach { line ->
                    Text("${line.name}: ${formatAmount(line.quantity)} × ${formatAmount(line.price)}", style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuietButton("Approve", enabled = !busy) {
                        scope.launch {
                            if (busy) return@launch
                            busy = true
                            error = ""
                            message = ""
                            val d = driverId
                            val t = transportId
                            if (d == null || t == null) {
                                error = "Choose a driver and a transport before approving."
                                busy = false
                                return@launch
                            }
                            when (
                                val result = api.decideOrder(
                                    ApproveOrderRequest(id = order.id, action = "approve", driverId = d, transportId = t),
                                )
                            ) {
                                is ApiResult.Ok -> {
                                    message = "Approved as sale #${result.value.id}."
                                    // Drop the card immediately so it cannot be decided again while reload runs.
                                    orders = orders.filterNot { it.id == order.id }
                                    reload()
                                }
                                is ApiResult.Err -> error = result.message
                            }
                            busy = false
                        }
                    }
                    QuietButton("Reject", danger = true, enabled = !busy) {
                        scope.launch {
                            if (busy) return@launch
                            busy = true
                            error = ""
                            message = ""
                            when (val result = api.decideOrder(ApproveOrderRequest(id = order.id, action = "reject"))) {
                                is ApiResult.Ok -> {
                                    message = "Rejected order #${order.id}."
                                    orders = orders.filterNot { it.id == order.id }
                                    reload()
                                }
                                is ApiResult.Err -> error = result.message
                            }
                            busy = false
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (busy) LoadingBox()
    }
}

@Composable
fun FinalSalesScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var from by remember { mutableStateOf(LocalDate.now().minusDays(7).toString()) }
    var to by remember { mutableStateOf(LocalDate.now().toString()) }
    var error by remember { mutableStateOf("") }
    var sales by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.ShopSale>()) }
    val scope = rememberCoroutineScope()
    fun load() {
        scope.launch {
            when (val result = api.sales(from.trim(), to.trim())) {
                is ApiResult.Ok -> sales = result.value.sales
                is ApiResult.Err -> { error = result.message; sales = emptyList() }
            }
        }
    }
    LaunchedEffect(Unit) { load() }
    MillScaffold("Sales", "Final sales", "Approved sales in a date range.", navItemsFor(staff, onNavigate), onSignOut) {
        MillTextField(from, { from = it }, "From")
        Spacer(Modifier.height(8.dp))
        MillTextField(to, { to = it }, "To")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Load sales", onClick = { load() })
        Spacer(Modifier.height(8.dp))
        AlertBanner(error)
        sales.forEach { sale ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("#${sale.id} · ${sale.date} · ${sale.staffName} · ${sale.customer}", fontWeight = FontWeight.SemiBold)
                Text(sale.status, color = Muted)
                sale.lines.forEach { line ->
                    Text(
                        "${line.name}: ${formatAmount(line.quantity - line.returned)} left of ${formatAmount(line.quantity)} @ ${formatAmount(line.price)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        if (sales.isEmpty() && error.isBlank()) NoteBanner("No sales in that range.")
    }
}

@Composable
fun SalesReportScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var from by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1).toString()) }
    var to by remember { mutableStateOf(LocalDate.now().toString()) }
    var error by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.SalesReportRow>()) }
    val scope = rememberCoroutineScope()
    fun load() {
        scope.launch {
            when (val result = api.salesReport(from.trim(), to.trim())) {
                is ApiResult.Ok -> rows = result.value.rows
                is ApiResult.Err -> { error = result.message; rows = emptyList() }
            }
        }
    }
    MillScaffold("Sales", "Sales report", "Grouped by SR, market, product, and category.", navItemsFor(staff, onNavigate), onSignOut) {
        MillTextField(from, { from = it }, "From")
        Spacer(Modifier.height(8.dp))
        MillTextField(to, { to = it }, "To")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Run report", onClick = { load() })
        Spacer(Modifier.height(8.dp))
        AlertBanner(error)
        rows.forEach { row ->
            Text(
                "${row.sr} · ${row.market} · ${row.product} (${row.category}): qty ${formatAmount(row.quantity)} · ${formatAmount(row.amount)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        if (rows.isEmpty() && error.isBlank()) NoteBanner("Choose dates and run the report.")
    }
}

@Composable
fun CommissionScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var cats by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.CommissionCategory>()) }
    LaunchedEffect(Unit) {
        when (val result = api.commission()) {
            is ApiResult.Ok -> cats = result.value.categories
            is ApiResult.Err -> error = result.message
        }
    }
    MillScaffold("Sales", "Category commission", "Percent of sale or taka per carton. Editing rates stays on the web for now.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        cats.forEach { cat ->
            Text(
                "${cat.name}: ${formatAmount(cat.rate)} ${if (cat.kind == "carton") "taka/carton" else "%"}",
                modifier = Modifier.padding(vertical = 6.dp),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseEntryScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var supplier by remember { mutableStateOf("") }
    var products by remember { mutableStateOf(emptyList<CatalogProduct>()) }
    var suppliers by remember { mutableStateOf(emptyList<String>()) }
    var productOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<CatalogProduct?>(null) }
    var qty by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val lines = remember { mutableStateListOf<OrderLineRequest>() }
    var names by remember { mutableStateOf(mapOf<Long, String>()) }
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        when (val catalog = api.shopCatalog()) {
            is ApiResult.Ok -> {
                products = catalog.value.products
                suppliers = catalog.value.suppliers
            }
            is ApiResult.Err -> error = catalog.message
        }
    }
    MillScaffold("Purchase", "Purchase entry", "Record a purchase; quantity is added to stock.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        NoteBanner(message)
        MillTextField(date, { date = it }, "Date")
        Spacer(Modifier.height(8.dp))
        MillTextField(supplier, { supplier = it }, "Supplier")
        if (suppliers.isNotEmpty()) {
            Text("Known: " + suppliers.take(8).joinToString(), color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = productOpen, onExpandedChange = { productOpen = it }) {
            OutlinedTextField(
                value = selected?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Product") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(productOpen) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = productOpen, onDismissRequest = { productOpen = false }) {
                products.forEach { p ->
                    DropdownMenuItem(
                        text = { Text(p.name) },
                        onClick = {
                            selected = p
                            price = p.supplierPrice.toString()
                            productOpen = false
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        MillTextField(qty, { qty = it }, "Quantity")
        Spacer(Modifier.height(8.dp))
        MillTextField(price, { price = it }, "Purchase rate")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Add line", onClick = {
            val p = selected
            val q = qty.toDoubleOrNull()
            val rate = price.toDoubleOrNull()
            if (p == null || q == null || q <= 0 || rate == null || rate < 0) {
                error = "Choose a product, quantity, and rate."
                return@PrimaryButton
            }
            lines.removeAll { it.productId == p.id }
            lines.add(OrderLineRequest(p.id, q, rate))
            names = names + (p.id to p.name)
            qty = ""
            error = ""
        })
        lines.forEach { line ->
            Text("${names[line.productId]}: ${formatAmount(line.quantity)} × ${formatAmount(line.price)}")
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Save purchase", busy = busy, onClick = {
            scope.launch {
                busy = true
                error = ""
                message = ""
                if (supplier.trim().isBlank() || lines.isEmpty()) {
                    error = "Enter the supplier and at least one product."
                    busy = false
                    return@launch
                }
                when (
                    val result = api.createPurchase(
                        CreatePurchaseRequest(date.trim(), supplier.trim(), lines.toList()),
                    )
                ) {
                    is ApiResult.Ok -> {
                        message = "Saved purchase #${result.value.id}."
                        error = ""
                        lines.clear()
                    }
                    is ApiResult.Err -> error = result.message
                }
                busy = false
            }
        })
    }
}

@Composable
fun PurchasesReportScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var purchases by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.ShopPurchase>()) }
    LaunchedEffect(Unit) {
        when (val result = api.purchases()) {
            is ApiResult.Ok -> purchases = result.value.purchases
            is ApiResult.Err -> error = result.message
        }
    }
    MillScaffold("Purchase", "Purchase report", "Recent purchases with supplier and lines.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        purchases.forEach { purchase ->
            Column(Modifier.padding(vertical = 8.dp)) {
                Text("#${purchase.id} · ${purchase.date} · ${purchase.supplier}", fontWeight = FontWeight.SemiBold)
                purchase.lines.forEach { line ->
                    Text("${line.name}: ${formatAmount(line.quantity)} × ${formatAmount(line.price)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (purchases.isEmpty() && error.isBlank()) NoteBanner("No purchases yet.")
    }
}

@Composable
fun SuppliersScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var canPay by remember { mutableStateOf(false) }
    var suppliers by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.SupplierBalance>()) }
    var selected by remember { mutableStateOf<Long?>(null) }
    var from by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1).toString()) }
    var to by remember { mutableStateOf(LocalDate.now().toString()) }
    var payAmount by remember { mutableStateOf("") }
    var payNote by remember { mutableStateOf("") }
    var statement by remember { mutableStateOf<com.chowdhurymills.android.data.SupplierStatement?>(null) }
    var payBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun reloadList() {
        scope.launch {
            when (val result = api.suppliers()) {
                is ApiResult.Ok -> {
                    canPay = result.value.canPay
                    suppliers = result.value.suppliers
                }
                is ApiResult.Err -> error = result.message
            }
        }
    }
    fun reloadStatement(forId: Long? = selected) {
        val id = forId ?: return
        scope.launch {
            when (val result = api.suppliers(id, from.trim(), to.trim())) {
                is ApiResult.Ok -> {
                    // Ignore responses that no longer match the selected supplier.
                    if (selected == id) statement = result.value.statement
                }
                is ApiResult.Err -> {
                    if (selected == id) {
                        error = result.message
                        statement = null
                    }
                }
            }
        }
    }
    LaunchedEffect(Unit) { reloadList() }
    MillScaffold("Purchase", "Supplier ledger", "What is owed to each supplier.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        NoteBanner(message)
        suppliers.forEach { s ->
            Text(
                "${s.name}: due ${formatAmount(s.due)} (bought ${formatAmount(s.purchased)} · paid ${formatAmount(s.paid)})",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selected = s.id
                        statement = null
                        error = ""
                        reloadStatement(s.id)
                    }
                    .padding(vertical = 6.dp),
                fontWeight = if (selected == s.id) FontWeight.Bold else FontWeight.Normal,
                color = Olive,
            )
        }
        Spacer(Modifier.height(8.dp))
        MillTextField(from, { from = it }, "From")
        Spacer(Modifier.height(8.dp))
        MillTextField(to, { to = it }, "To")
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Load statement", onClick = {
            statement = null
            reloadStatement()
        })
        statement?.let { st ->
            val supplierName = suppliers.firstOrNull { it.id == st.supplierId }?.name
                ?: "Supplier #${st.supplierId}"
            Spacer(Modifier.height(8.dp))
            Text(supplierName, fontWeight = FontWeight.SemiBold)
            Text("Opening ${formatAmount(st.opening)} (${st.openingKind}) → closing ${formatAmount(st.closing)} (${st.closingKind})")
            st.rows.forEach { row ->
                Text("${row.date}: ${row.detail} · bal ${formatAmount(row.balance)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        val payTarget = statement
        if (canPay && payTarget != null && payTarget.supplierId == selected) {
            Spacer(Modifier.height(12.dp))
            MillTextField(payAmount, { payAmount = it }, "Payment amount")
            Spacer(Modifier.height(8.dp))
            MillTextField(payNote, { payNote = it }, "Note")
            Spacer(Modifier.height(8.dp))
            PrimaryButton("Record payment", busy = payBusy, onClick = {
                scope.launch {
                    payBusy = true
                    error = ""
                    message = ""
                    val amt = payAmount.toDoubleOrNull()
                    val id = payTarget.supplierId
                    if (amt == null || amt <= 0) {
                        error = "Enter the amount paid."
                        payBusy = false
                        return@launch
                    }
                    when (
                        val result = api.paySupplier(
                            SupplierPayRequest(id, LocalDate.now().toString(), amt, payNote.trim()),
                        )
                    ) {
                        is ApiResult.Ok -> {
                            message = "Payment saved."
                            payAmount = ""
                            payNote = ""
                            reloadList()
                            reloadStatement(id)
                        }
                        is ApiResult.Err -> error = result.message
                    }
                    payBusy = false
                }
            })
        }
    }
}

@Composable
fun CustomerLedgerScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var customers by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.CustomerDue>()) }
    var total by remember { mutableStateOf(0.0) }
    var selected by remember { mutableStateOf<Long?>(null) }
    var ledgerLoadToken by remember { mutableStateOf(0) }
    var ledger by remember { mutableStateOf<com.chowdhurymills.android.data.CustomerLedgerResponse?>(null) }
    LaunchedEffect(Unit) {
        when (val result = api.customerDues()) {
            is ApiResult.Ok -> {
                customers = result.value.customers
                total = result.value.total
            }
            is ApiResult.Err -> error = result.message
        }
    }
    // selected + load token: newer taps cancel in-flight work; same-row tap retries after failure.
    LaunchedEffect(selected, ledgerLoadToken) {
        val id = selected ?: return@LaunchedEffect
        if (ledgerLoadToken == 0) return@LaunchedEffect
        ledger = null
        error = ""
        when (val result = api.customerLedger(id)) {
            is ApiResult.Ok -> ledger = result.value
            is ApiResult.Err -> error = result.message
        }
    }
    MillScaffold("Reports", "Customer ledger", "Credits and dues by customer. Total ${formatAmount(total)}.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        customers.forEach { c ->
            Text(
                "${c.name} · ${c.staffName}: ${formatAmount(c.due)}",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selected = c.id
                        ledgerLoadToken += 1
                    }
                    .padding(vertical = 6.dp),
                fontWeight = if (selected == c.id) FontWeight.Bold else FontWeight.Normal,
                color = Olive,
            )
        }
        ledger?.let { body ->
            Spacer(Modifier.height(12.dp))
            Text("${body.customer.name} due ${formatAmount(body.due)}", fontWeight = FontWeight.SemiBold)
            body.lines.forEach { line ->
                Text("${line.date} · ${line.kind} ${formatAmount(line.amount)} · bal ${formatAmount(line.balance)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun SrDueScreen(staff: Staff, api: MillApi, onBack: () -> Unit, onSignOut: () -> Unit, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf(emptyList<com.chowdhurymills.android.data.SrDueRep>()) }
    var total by remember { mutableStateOf(0.0) }
    LaunchedEffect(Unit) {
        when (val result = api.srDues()) {
            is ApiResult.Ok -> {
                reps = result.value.reps
                total = result.value.total
            }
            is ApiResult.Err -> error = result.message
        }
    }
    MillScaffold("Reports", "SR due", "What each SR’s customers still owe. Total ${formatAmount(total)}.", navItemsFor(staff, onNavigate), onSignOut) {
        AlertBanner(error)
        reps.forEach { rep ->
            Text("${rep.name}: ${formatAmount(rep.total)}", fontWeight = FontWeight.SemiBold, color = Olive)
            rep.markets.forEach { market ->
                Text("  ${market.name}: ${formatAmount(market.total)}", style = MaterialTheme.typography.bodyMedium)
                market.customers.filter { it.due != 0.0 }.forEach { c ->
                    Text("    ${c.name}: ${formatAmount(c.due)}", style = MaterialTheme.typography.bodyMedium, color = Muted)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
