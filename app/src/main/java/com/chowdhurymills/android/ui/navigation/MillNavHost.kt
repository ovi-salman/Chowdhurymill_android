package com.chowdhurymills.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chowdhurymills.android.data.ApiResult
import com.chowdhurymills.android.data.MillApi
import com.chowdhurymills.android.data.MillCatalog
import com.chowdhurymills.android.data.SessionStore
import com.chowdhurymills.android.data.Staff
import com.chowdhurymills.android.ui.components.LoadingBox
import com.chowdhurymills.android.ui.screens.ApproveOrdersScreen
import com.chowdhurymills.android.ui.screens.BalancesScreen
import com.chowdhurymills.android.ui.screens.CategoryStockScreen
import com.chowdhurymills.android.ui.screens.CommissionScreen
import com.chowdhurymills.android.ui.screens.CreateAccountScreen
import com.chowdhurymills.android.ui.screens.CurrentStockScreen
import com.chowdhurymills.android.ui.screens.CustomerLedgerScreen
import com.chowdhurymills.android.ui.screens.DayScreen
import com.chowdhurymills.android.ui.screens.DayStockScreen
import com.chowdhurymills.android.ui.screens.DirectoryScreen
import com.chowdhurymills.android.ui.screens.FinalSalesScreen
import com.chowdhurymills.android.ui.screens.HomeScreen
import com.chowdhurymills.android.ui.screens.LedgerScreen
import com.chowdhurymills.android.ui.screens.LoginScreen
import com.chowdhurymills.android.ui.screens.PlaceOrderScreen
import com.chowdhurymills.android.ui.screens.PostingScreen
import com.chowdhurymills.android.ui.screens.PurchaseEntryScreen
import com.chowdhurymills.android.ui.screens.PurchasesReportScreen
import com.chowdhurymills.android.ui.screens.SalesReportScreen
import com.chowdhurymills.android.ui.screens.ServerSettingsScreen
import com.chowdhurymills.android.ui.screens.SrDueScreen
import com.chowdhurymills.android.ui.screens.StaffPlaceholderScreen
import com.chowdhurymills.android.ui.screens.SuppliersScreen

@Composable
fun MillNavHost(api: MillApi, store: SessionStore) {
    val nav = rememberNavController()
    var staff by remember { mutableStateOf<Staff?>(null) }
    var bootstrapped by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        when (val result = api.me()) {
            is ApiResult.Ok -> staff = result.value.staff
            is ApiResult.Err -> staff = null
        }
        bootstrapped = true
    }

    if (!bootstrapped) {
        LoadingBox()
        return
    }

    fun goHome(next: Staff?) {
        staff = next
        nav.navigate("home") {
            popUpTo("login") { inclusive = true }
            launchSingleTop = true
        }
    }

    fun signOut() {
        // Fire and forget; clear local session regardless.
        staff = null
        nav.navigate("login") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val start = if (staff != null) "home" else "login"

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(
                api = api,
                store = store,
                onSignedIn = { goHome(it) },
                onOpenSettings = { nav.navigate("settings") },
            )
        }
        composable("settings") {
            ServerSettingsScreen(
                store = store,
                onBack = { nav.popBackStack() },
            )
        }
        composable("home") {
            val current = staff
            if (current == null) {
                LaunchedEffect(Unit) { nav.navigate("login") { popUpTo(0) { inclusive = true } } }
                LoadingBox()
            } else {
                HomeScreen(
                    staff = current,
                    api = api,
                    onOpen = { route -> nav.navigate(route) },
                    onSignOutAsync = {
                        api.logout()
                        signOut()
                    },
                )
            }
        }
        composable("directory") {
            Guarded(staff, "directory", nav) { current ->
                DirectoryScreen(
                    staff = current,
                    api = api,
                    onBack = { nav.popBackStack() },
                    onOpenLedger = { name -> nav.navigate("ledger?name=${android.net.Uri.encode(name)}") },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable(
            route = "ledger?name={name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType; defaultValue = "" }),
        ) { entry ->
            Guarded(staff, "ledger", nav, alsoOwn = true) { current ->
                LedgerScreen(
                    staff = current,
                    api = api,
                    initialName = entry.arguments?.getString("name").orEmpty(),
                    ranged = false,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("range") {
            Guarded(staff, "range", nav) { current ->
                LedgerScreen(
                    staff = current,
                    api = api,
                    initialName = "",
                    ranged = true,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("own_ledger") {
            Guarded(staff, "own_ledger", nav) { current ->
                LedgerScreen(
                    staff = current,
                    api = api,
                    initialName = "",
                    ranged = false,
                    ownOnly = true,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("day") {
            Guarded(staff, "day", nav) { current ->
                DayScreen(
                    staff = current,
                    api = api,
                    printable = false,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("print") {
            Guarded(staff, "print", nav) { current ->
                DayScreen(
                    staff = current,
                    api = api,
                    printable = true,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("balances") {
            Guarded(staff, "balances", nav) { current ->
                BalancesScreen(
                    staff = current,
                    api = api,
                    creditOnly = false,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("credit") {
            Guarded(staff, "credit", nav) { current ->
                BalancesScreen(
                    staff = current,
                    api = api,
                    creditOnly = true,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("create") {
            Guarded(staff, "create", nav) { current ->
                CreateAccountScreen(
                    staff = current,
                    api = api,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("posting") {
            Guarded(staff, "posting", nav) { current ->
                PostingScreen(
                    staff = current,
                    api = api,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("staff") {
            Guarded(staff, "staff", nav, adminOnly = true) { current ->
                StaffPlaceholderScreen(
                    staff = current,
                    onBack = { nav.popBackStack() },
                    onSignOut = { signOut() },
                    onNavigate = { nav.navigate(it) },
                )
            }
        }
        composable("place_order") {
            Guarded(staff, "place_order", nav) { current ->
                PlaceOrderScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("approve_orders") {
            Guarded(staff, "approve_orders", nav) { current ->
                ApproveOrdersScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("final_sales") {
            Guarded(staff, "final_sales", nav) { current ->
                FinalSalesScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("sales_report") {
            Guarded(staff, "sales_report", nav) { current ->
                SalesReportScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("commission") {
            Guarded(staff, "commission", nav) { current ->
                CommissionScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("purchase") {
            Guarded(staff, "purchase", nav) { current ->
                PurchaseEntryScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("purchases") {
            Guarded(staff, "purchase_report", nav) { current ->
                PurchasesReportScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("suppliers") {
            Guarded(staff, "supplier_ledger", nav) { current ->
                SuppliersScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("stock") {
            Guarded(staff, "stock", nav) { current ->
                DayStockScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("stock_current") {
            Guarded(staff, "stock_current", nav) { current ->
                CurrentStockScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("stock_category") {
            Guarded(staff, "stock_category", nav) { current ->
                CategoryStockScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("customer_ledger") {
            Guarded(staff, "customer_ledger", nav) { current ->
                CustomerLedgerScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
        composable("sr_due") {
            Guarded(staff, "sr_due", nav) { current ->
                SrDueScreen(current, api, { nav.popBackStack() }, { signOut() }, { nav.navigate(it) })
            }
        }
    }
}

@Composable
private fun Guarded(
    staff: Staff?,
    key: String,
    nav: androidx.navigation.NavHostController,
    alsoOwn: Boolean = false,
    adminOnly: Boolean = false,
    content: @Composable (Staff) -> Unit,
) {
    val current = staff
    if (current == null) {
        LaunchedEffect(Unit) { nav.navigate("login") { popUpTo(0) { inclusive = true } } }
        LoadingBox()
        return
    }
    val allowed = when {
        adminOnly -> current.staffType == "Admin"
        alsoOwn -> MillCatalog.allows(current, key) || MillCatalog.allows(current, "own_ledger")
        else -> MillCatalog.allows(current, key)
    }
    if (!allowed) {
        LaunchedEffect(Unit) { nav.popBackStack() }
        LoadingBox()
        return
    }
    content(current)
}

fun navItemsFor(staff: Staff, onNavigate: (String) -> Unit): List<Pair<String, () -> Unit>> {
    return listOfNotNull(
        "Home" to { onNavigate("home") },
        if (MillCatalog.allows(staff, "posting")) "Daily posting" to { onNavigate("posting") } else null,
        if (MillCatalog.allows(staff, "day")) "By date" to { onNavigate("day") } else null,
        if (MillCatalog.allows(staff, "directory")) "Directory" to { onNavigate("directory") } else null,
        if (MillCatalog.allows(staff, "ledger")) "Ledger" to { onNavigate("ledger") } else null,
        if (MillCatalog.allows(staff, "own_ledger")) "My account" to { onNavigate("own_ledger") } else null,
        if (MillCatalog.allows(staff, "place_order")) "Place order" to { onNavigate("place_order") } else null,
        if (MillCatalog.allows(staff, "approve_orders")) "Approve" to { onNavigate("approve_orders") } else null,
        if (MillCatalog.allows(staff, "final_sales")) "Sales" to { onNavigate("final_sales") } else null,
        if (MillCatalog.allows(staff, "stock_current")) "Stock" to { onNavigate("stock_current") } else null,
        if (MillCatalog.allows(staff, "purchase")) "Purchase" to { onNavigate("purchase") } else null,
        if (MillCatalog.allows(staff, "supplier_ledger")) "Suppliers" to { onNavigate("suppliers") } else null,
        if (MillCatalog.allows(staff, "customer_ledger")) "Customers" to { onNavigate("customer_ledger") } else null,
        if (staff.staffType == "Admin") "Staff" to { onNavigate("staff") } else null,
    )
}
