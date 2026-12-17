package com.gualotuna.shopapp.presentation.ui.uipublic.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gualotuna.shopapp.presentation.viewmodel.CartItem
import com.gualotuna.shopapp.presentation.viewmodel.CartViewModel
import com.gualotuna.shopapp.presentation.viewmodel.CheckoutState
import com.gualotuna.shopapp.theme.Accent
import com.gualotuna.shopapp.theme.AccentOnDark
import com.gualotuna.shopapp.theme.Border
import com.gualotuna.shopapp.theme.Error
import com.gualotuna.shopapp.theme.Surface2
import com.gualotuna.shopapp.theme.TextSecondary
import java.util.Locale

private fun money(amount: Double) = "$%.2f".format(Locale.US, amount)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    cartViewModel: CartViewModel,
    isAuthenticated: Boolean,
    onDismiss: () -> Unit,
    onLoginRequired: () -> Unit,
    onOrderSuccess: (Int) -> Unit,
) {
    val items by cartViewModel.items.collectAsState()
    val subtotal by cartViewModel.subtotal.collectAsState()
    val totalWithTax by cartViewModel.totalWithTax.collectAsState()
    val checkoutState by cartViewModel.checkoutState.collectAsState()
    val processing = checkoutState == CheckoutState.Loading
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || cartViewModel.checkoutState.value != CheckoutState.Loading },
    )

    LaunchedEffect(checkoutState) {
        (checkoutState as? CheckoutState.Success)?.let {
            onOrderSuccess(it.orderId)
            cartViewModel.resetCheckout()
        }
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = {
            if (!processing) {
                cartViewModel.resetCheckout()
                onDismiss()
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Border) },
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Mi carrito", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (items.isNotEmpty()) {
                        val count = items.sumOf { it.quantity }
                        Text(
                            if (count == 1) "1 producto" else "$count productos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                if (items.isNotEmpty()) {
                    IconButton(onClick = cartViewModel::clearCart, enabled = !processing) {
                        Icon(Icons.Default.DeleteOutline, "Vaciar", tint = Error)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Border)
            if (items.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 52.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Tu carrito está vacío", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Añade productos desde el catálogo", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 320.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            enabled = !processing,
                            onIncrease = { cartViewModel.updateQuantity(item.product.id, item.quantity + 1) },
                            onDecrease = { cartViewModel.updateQuantity(item.product.id, item.quantity - 1) },
                            onRemove = { cartViewModel.removeItem(item.product.id) },
                        )
                    }
                }
                HorizontalDivider(color = Border)
                Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    TotalRow("Subtotal", subtotal)
                    Spacer(Modifier.height(4.dp))
                    TotalRow("IVA (15%)", totalWithTax - subtotal)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Border)
                    TotalRow("Total", totalWithTax, isFinal = true)
                }
                val error = checkoutState as? CheckoutState.Error
                if (error != null || !isAuthenticated) {
                    val color = if (error != null) Error else Accent
                    Surface(
                        color = color.copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    ) {
                        Text(
                            error?.message ?: "💡 Inicia sesión para confirmar el pedido",
                            color = color,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Button(
                    onClick = { if (isAuthenticated) cartViewModel.checkout() else onLoginRequired() },
                    enabled = !processing,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Accent.copy(alpha = 0.5f),
                        disabledContentColor = AccentOnDark,
                    ),
                ) {
                    if (processing) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = AccentOnDark, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        when {
                            processing -> "Procesando..."
                            !isAuthenticated -> "Iniciar sesión para comprar"
                            else -> "Confirmar — ${money(totalWithTax)}"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    enabled: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
) {
    val product = item.product
    Surface(color = Surface2, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (product.imageUrl != null) {
                    AsyncImage(product.imageUrl, product.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text("📦", fontSize = 24.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                Text("${money(product.price)} / ud.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease, enabled = enabled, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Remove, "Restar ${product.name}", Modifier.size(16.dp))
                    }
                    Text(item.quantity.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(
                        onClick = onIncrease,
                        enabled = enabled && item.quantity < product.stock,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Default.Add, "Sumar ${product.name}", Modifier.size(16.dp))
                    }
                }
                Text(
                    money(product.price * item.quantity),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                )
            }
            IconButton(onClick = onRemove, enabled = enabled, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Close, "Quitar ${product.name}", Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun TotalRow(label: String, value: Double, isFinal: Boolean = false) {
    val style = if (isFinal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style, color = if (isFinal) MaterialTheme.colorScheme.onSurface else TextSecondary)
        Text(
            money(value),
            style = style,
            color = if (isFinal) Accent else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isFinal) FontWeight.ExtraBold else FontWeight.SemiBold,
        )
    }
}
