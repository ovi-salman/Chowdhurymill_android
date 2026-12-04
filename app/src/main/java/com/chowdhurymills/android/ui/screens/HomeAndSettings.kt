package com.chowdhurymills.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chowdhurymills.android.data.MillApi
import com.chowdhurymills.android.data.MillCatalog
import com.chowdhurymills.android.data.SessionStore
import com.chowdhurymills.android.data.Staff
import com.chowdhurymills.android.ui.components.DeskCardView
import com.chowdhurymills.android.ui.components.MillScaffold
import com.chowdhurymills.android.ui.components.MillTextField
import com.chowdhurymills.android.ui.components.NoteBanner
import com.chowdhurymills.android.ui.components.PrimaryButton
import com.chowdhurymills.android.ui.navigation.navItemsFor
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    staff: Staff,
    api: MillApi,
    onOpen: (String) -> Unit,
    onSignOutAsync: suspend () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val eyebrow = when {
        staff.staffType == "Admin" -> "Admin desk"
        staff.permissions.all { it == "own_ledger" } || staff.staffType == "SR" && staff.permissions.isEmpty() -> "SR desk"
        else -> "${staff.staffType} desk"
    }
    val title = if (eyebrow == "SR desk") "Your account book" else "Today’s mill desk"
    val lede = when (eyebrow) {
        "Admin desk" -> "Accounts, shop, stock, and purchases your role can open — plus today’s summary."
        "SR desk" -> "Open your ledger, place orders, and use the shop pages this role allows."
        else -> "The Accounts and shop pages this role can open."
    }
    val cards = MillCatalog.cardsFor(staff)
    val webOnly = MillCatalog.hasWebOnlyPermissions(staff)

    MillScaffold(
        eyebrow = eyebrow,
        title = title,
        lede = lede,
        navLabels = navItemsFor(staff, onOpen),
        onSignOut = {
            scope.launch { onSignOutAsync() }
        },
    ) {
        if (staff.staffType == "Admin") {
            AdminHomeSummary(api)
        }
        if (webOnly) {
            NoteBanner(
                "Settings (company, products, staff users, backup) stay on the web desk. " +
                    "Accounts and shop pages your role allows are on this phone.",
            )
            Spacer(Modifier.height(12.dp))
        }
        if (cards.isEmpty()) {
            NoteBanner("This role has no phone pages yet. Use the web app, or ask an admin to grant permissions.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cards.forEach { card ->
                    DeskCardView(card) { onOpen(card.route) }
                }
            }
        }
    }
}

@Composable
fun ServerSettingsScreen(
    store: SessionStore,
    onBack: () -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        url = store.baseUrl()
    }

    MillScaffold(
        eyebrow = "Connection",
        title = "Mill server",
        lede = "Default is the public mill at https://chowdhurymills.apps.grok.bot. Change only for a private LAN server (for example http://192.168.1.10:3000 or emulator http://10.0.2.2:3210).",
        navLabels = listOf("Back" to onBack),
    ) {
        MillTextField(url, { url = it; saved = false }, "Base URL")
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = if (saved) "Saved" else "Save address",
            onClick = {
                scope.launch {
                    if (store.setBaseUrl(url)) {
                        store.clearSession()
                    }
                    saved = true
                }
            },
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = "Use public mill",
            onClick = {
                url = "https://chowdhurymills.apps.grok.bot"
                scope.launch {
                    if (store.setBaseUrl(url)) {
                        store.clearSession()
                    }
                    saved = true
                }
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Mutating requests send an Origin header matching this host so the web API’s same-origin check accepts the app.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun StaffPlaceholderScreen(
    staff: Staff,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    MillScaffold(
        eyebrow = "People",
        title = "Staff",
        lede = "Staff, roles, and settings stay on the web desk. Sign in as Admin at https://chowdhurymills.apps.grok.bot to manage people and permissions.",
        navLabels = navItemsFor(staff, onNavigate),
        onSignOut = onSignOut,
    ) {
        NoteBanner("Coming next on phone: create staff, reset passwords, and assign role permissions.")
        Spacer(Modifier.height(12.dp))
        PrimaryButton(text = "Back to desk", onClick = onBack)
    }
}
