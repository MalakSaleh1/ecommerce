package com.route.ecommerce.wishlist.presentation

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.route.ecommerce.R
import com.route.ecommerce.wishlist.domain.AppError
import com.route.ecommerce.wishlist.domain.WishlistProduct
import java.text.NumberFormat
import java.util.Locale

private val Navy = Color(0xFF004182)
private val Ink = Color(0xFF06004F)
private val CardBorder = Color(0x4D004182)

enum class Tab { Home, Categories, Profile }

@Composable
fun WishlistRoute(
    onCartClick: () -> Unit,
    onTabClick: (Tab) -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: WishlistViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.load() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        if (message is UiMessage.Failed && message.error == AppError.Unauthorized) {
            viewModel.onMessageShown()
            onSessionExpired()
            return@LaunchedEffect
        }
        snackbar.showSnackbar(
            when (message) {
                UiMessage.AddedToCart -> context.getString(R.string.wishlist_added_to_cart)
                UiMessage.Removed -> context.getString(R.string.wishlist_removed)
                is UiMessage.Failed -> message.error.text(context)
            }
        )
        viewModel.onMessageShown()
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BottomBar(onTabClick) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            Header(state.query, viewModel::onQueryChange, onCartClick)
            val error = state.error
            when {
                state.isLoading && state.products.isEmpty() -> Centered { CircularProgressIndicator(color = Navy) }
                error != null -> Centered {
                    Text(error.text(context), color = Ink, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    val expired = error == AppError.Unauthorized
                    PrimaryButton(
                        text = stringResource(if (expired) R.string.wishlist_login else R.string.wishlist_retry),
                        onClick = if (expired) onSessionExpired else viewModel::load,
                    )
                }
                state.visibleProducts.isEmpty() -> Centered {
                    Text(stringResource(R.string.wishlist_empty), color = Ink)
                }
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                ) {
                    items(state.visibleProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            busy = product.id in state.busyIds,
                            onRemove = { viewModel.onRemove(product.id) },
                            onAddToCart = { viewModel.onAddToCart(product.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(query: String, onQueryChange: (String) -> Unit, onCartClick: () -> Unit) {
    Text("Route", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            shape = CircleShape,
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Navy) },
            placeholder = { Text(stringResource(R.string.wishlist_search), fontSize = 14.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Navy,
                unfocusedBorderColor = Navy,
            ),
        )
        IconButton(onClick = onCartClick) {
            Icon(Icons.Outlined.ShoppingCart, stringResource(R.string.wishlist_cart), tint = Navy)
        }
    }
}

@Composable
private fun ProductCard(
    product: WishlistProduct,
    busy: Boolean,
    onRemove: () -> Unit,
    onAddToCart: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 112.dp, height = 120.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Column(Modifier.weight(1f).padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        product.title,
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onRemove, enabled = !busy) {
                        Icon(Icons.Filled.Favorite, stringResource(R.string.wishlist_remove), tint = Navy)
                    }
                }
                // The design shows a color here; the API model has none, so the brand is shown.
                Text(product.brand.orEmpty(), color = Ink, fontSize = 13.sp, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(product.price.egp(), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        product.oldPrice?.let {
                            Text(
                                it.egp(),
                                color = CardBorder.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                textDecoration = TextDecoration.LineThrough,
                            )
                        }
                    }
                    PrimaryButton(stringResource(R.string.wishlist_add_to_cart), onAddToCart, enabled = !busy)
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Navy),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) { Text(text, fontSize = 13.sp) }
}

@Composable
private fun Centered(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun BottomBar(onTabClick: (Tab) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Navy)
            .navigationBarsPadding()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        IconButton({ onTabClick(Tab.Home) }) { Icon(Icons.Outlined.Home, "Home", tint = Color.White) }
        IconButton({ onTabClick(Tab.Categories) }) { Icon(Icons.Outlined.GridView, "Categories", tint = Color.White) }
        IconButton({}, Modifier.background(Color.White, CircleShape)) {
            Icon(Icons.Outlined.FavoriteBorder, "Wishlist", tint = Navy)
        }
        IconButton({ onTabClick(Tab.Profile) }) { Icon(Icons.Outlined.Person, "Profile", tint = Color.White) }
    }
}

private fun Double.egp(): String = "EGP " + NumberFormat.getNumberInstance(Locale.US).format(this)

private fun AppError.text(context: Context): String = when (this) {
    AppError.NoInternet -> context.getString(R.string.wishlist_no_internet)
    AppError.Timeout -> context.getString(R.string.wishlist_timeout)
    AppError.Unauthorized -> context.getString(R.string.wishlist_unauthorized)
    is AppError.Server -> message ?: context.getString(R.string.wishlist_server_error)
    AppError.Unknown -> context.getString(R.string.wishlist_unknown_error)
}
