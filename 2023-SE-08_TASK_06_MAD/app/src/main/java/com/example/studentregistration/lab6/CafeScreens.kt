package com.example.studentregistration.lab6

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
private fun ScreenHeader(title: String, onBack: (() -> Unit)? = null) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("Back") }
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}

// ---------------- Menu tab ----------------

@Composable
fun MenuListScreen(
    items: List<MenuItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp)) {
        ScreenHeader("Menu")
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { it.id }) { item ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(item.category)
                        Text("Rs ${item.price}")
                    }
                }
            }
        }
    }
}

@Composable
fun ItemDetailScreen(
    item: MenuItem?,
    onAddToCart: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Item Detail", onBack)
        if (item == null) {
            Text("Item not found")
        } else {
            Text(item.name, style = MaterialTheme.typography.titleLarge)
            Text("Category: ${item.category}")
            Text("Price: Rs ${item.price}")
            Button(onClick = onAddToCart) { Text("Add to cart") }
        }
    }
}

// ---------------- Cart tab ----------------

@Composable
fun CartScreen(
    lines: List<CartLine>,
    onCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Cart")
        if (lines.isEmpty()) {
            Text("Your cart is empty")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(lines, key = { it.item.id }) { line ->
                    Text("${line.item.name} x ${line.quantity} = Rs ${line.subtotal}")
                }
            }
            Text(
                "Total: Rs ${lines.sumOf { it.subtotal }}",
                style = MaterialTheme.typography.titleMedium
            )
            Button(onClick = onCheckout) { Text("Checkout") }
        }
    }
}

@Composable
fun CheckoutScreen(
    total: Int,
    onPlaceOrder: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Checkout", onBack)
        Text("Order total: Rs $total")
        Button(onClick = onPlaceOrder) { Text("Place order") }
    }
}

@Composable
fun OrderPlacedScreen(
    orderNumber: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Order Placed")
        Text("Order number: #$orderNumber")
        Button(onClick = onDone) { Text("Done") }
    }
}

// ---------------- Account tab ----------------

@Composable
fun AccountScreen(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Account")
        Text("Signed in as Guest")
        Button(onClick = onOpenSettings) { Text("Settings") }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenHeader("Settings", onBack)
        Text("Notifications: On")
    }
}

// ---------------- Previews ----------------

@Preview(showBackground = true)
@Composable
fun MenuListScreenPreview() {
    MaterialTheme { MenuListScreen(items = menuItems, onItemClick = {}) }
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    MaterialTheme {
        CartScreen(
            lines = listOf(CartLine(menuItems[2], 2), CartLine(menuItems[3], 1)),
            onCheckout = {}
        )
    }
}