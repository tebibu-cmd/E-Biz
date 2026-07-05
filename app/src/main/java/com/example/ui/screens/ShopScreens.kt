@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.CheckoutResult
import com.example.ui.ShopViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

// ==========================================
// UTILS & REUSABLE COMPONENTS
// ==========================================

@Composable
fun ProductGradientBrush(index: Int): Brush {
    val colors = when (index) {
        1 -> ProductGradient1
        2 -> ProductGradient2
        3 -> ProductGradient3
        4 -> ProductGradient4
        5 -> ProductGradient5
        else -> ProductGradient0
    }
    return Brush.linearGradient(
        colors = colors,
        start = Offset(0f, 0f),
        end = Offset(400f, 400f)
    )
}

@Composable
fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "electronics" -> Icons.Default.DeveloperBoard
        "footwear" -> Icons.Default.Hiking
        "clothing" -> Icons.Default.Checkroom
        "accessories" -> Icons.Default.ShoppingBag
        else -> Icons.Default.LocalMall
    }
}

/**
 * Draws a breathtaking premium graphic canvas for product representations.
 */
@Composable
fun ProductGraphic(
    gradientIndex: Int,
    category: String,
    modifier: Modifier = Modifier
) {
    val brush = ProductGradientBrush(gradientIndex)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .drawBehind {
                val width = size.width
                val height = size.height
                val radius = (width.coerceAtMost(height) / 3f)

                // Draw luxury glowing orbits
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = radius + (15.dp.toPx() * kotlin.math.sin(Math.toRadians(phase.toDouble())).toFloat()),
                    center = Offset(width / 2f, height / 2f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = radius * 1.4f,
                    center = Offset(width * 0.8f, height * 0.2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.35f),
            modifier = Modifier.size(54.dp)
        ) {
            Icon(
                imageVector = getCategoryIcon(category),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .padding(12.dp)
                    .size(28.dp)
            )
        }
    }
}

// ==========================================
// SCREEN: HOME CATALOG
// ==========================================

@Composable
fun HomeScreen(
    viewModel: ShopViewModel,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userFunds by viewModel.userFunds.collectAsState()
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EXPLORE",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Apex Boutique",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = IceWhite
                    )
                }
                // Virtual Funds Indicator
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, BorderNavy),
                    modifier = Modifier.clickable { /* No-op, just visual */ }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = BrightCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format("$%.2f", userFunds),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, BorderNavy), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Boutique Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Overlay Gradient for text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "NEW SUMMER DROP",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Up to 30% Off Gadgets",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search premium goods...", color = PaleSilver.copy(alpha = 0.5f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_bar"),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = BrightCyan) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = PaleSilver)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = PaleSilver,
                    focusedBorderColor = BrightCyan,
                    unfocusedBorderColor = BorderNavy,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard
                ),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Horizontal Category Tabs
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    val containerColor = if (isSelected) BrightCyan else SlateCard
                    val textColor = if (isSelected) SpaceDark else Color.White
                    val borderStroke = if (isSelected) null else BorderStroke(1.dp, BorderNavy)

                    Surface(
                        onClick = { viewModel.setSelectedCategory(category) },
                        shape = RoundedCornerShape(20.dp),
                        color = containerColor,
                        border = borderStroke,
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("category_tab_$category")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (category != "All") {
                                Icon(
                                    imageVector = getCategoryIcon(category),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = textColor
                                )
                            }
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        // Empty State or Grid
        if (products.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "No products",
                        tint = HotPink,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No items match your search",
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Try searching for another keyword or browse other categories.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaleSilver,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // LazyVerticalGrid doesn't fit natively inside a LazyColumn, so we use grid chunks or simple calculations
            // to display a beautiful staggered / two-column catalog!
            val chunked = products.chunked(2)
            items(chunked) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // First Item
                    val first = pair[0]
                    ProductCard(
                        product = first,
                        onClick = { onProductClick(first.id) },
                        modifier = Modifier.weight(1f)
                    )

                    // Second Item (or placeholder to fill space)
                    if (pair.size > 1) {
                        val second = pair[1]
                        ProductCard(
                            product = second,
                            onClick = { onProductClick(second.id) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, BorderNavy),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            // Breathtaking Interactive Graphic Canvas
            ProductGraphic(
                gradientIndex = product.gradientColorIndex,
                category = product.category,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFB703),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = product.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("$%.2f", product.price),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    
                    // Stock badge
                    val isOutOfStock = product.stock <= 0
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isOutOfStock) HotPink.copy(alpha = 0.15f) 
                                else BrightCyan.copy(alpha = 0.15f)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isOutOfStock) "Out of Stock" else "${product.stock} left",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOutOfStock) HotPink else BrightCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: PRODUCT DETAIL
// ==========================================

@Composable
fun ProductDetailScreen(
    productId: Int,
    viewModel: ShopViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val product = products.find { it.id == productId }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var quantity by remember { mutableIntStateOf(1) }
    var selectedColor by remember { mutableStateOf("Default") }
    var selectedSize by remember { mutableStateOf("Standard") }

    val colorsOptions = listOf("Midnight Dark", "Electric Teal", "Sleek Silver")
    val sizeOptions = listOf("Small", "Medium", "Large")

    if (product == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SpaceDark),
            contentAlignment = Alignment.Center
        ) {
            Text("Product not found", color = IceWhite)
        }
        return;
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Product Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SpaceDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = BrightCyan
                )
            )
        },
        containerColor = SpaceDark,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Big Beautiful Category Product Graphic
            ProductGraphic(
                gradientIndex = product.gradientColorIndex,
                category = product.category,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .padding(16.dp)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Category & Rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.category.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFB703),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = product.rating.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(148 reviews)",
                            style = MaterialTheme.typography.bodySmall,
                            color = PaleSilver
                        )
                    }
                }

                // Name
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = IceWhite
                )

                // Price & Stock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("$%.2f", product.price),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    val isOutOfStock = product.stock <= 0
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isOutOfStock) HotPink.copy(alpha = 0.15f) else BrightCyan.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, if (isOutOfStock) HotPink else BrightCyan)
                    ) {
                        Text(
                            text = if (isOutOfStock) "Out of Stock" else "In Stock: ${product.stock} available",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isOutOfStock) HotPink else BrightCyan
                        )
                    }
                }

                Divider(color = BorderNavy)

                // Description
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaleSilver,
                        lineHeight = 22.sp
                    )
                }

                Divider(color = BorderNavy)

                // Color Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Color",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colorsOptions.forEach { color ->
                            val isColorSelected = selectedColor == color
                            FilterChip(
                                selected = isColorSelected,
                                onClick = { selectedColor = color },
                                label = { Text(color) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrightCyan,
                                    selectedLabelColor = SpaceDark,
                                    containerColor = SlateCard,
                                    labelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    selectedBorderColor = BrightCyan,
                                    borderColor = BorderNavy,
                                    enabled = true,
                                    selected = isColorSelected
                                ),
                                modifier = Modifier.testTag("color_chip_$color")
                            )
                        }
                    }
                }

                // Size Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Size",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        sizeOptions.forEach { size ->
                            val isSizeSelected = selectedSize == size
                            FilterChip(
                                selected = isSizeSelected,
                                onClick = { selectedSize = size },
                                label = { Text(size) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrightCyan,
                                    selectedLabelColor = SpaceDark,
                                    containerColor = SlateCard,
                                    labelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    selectedBorderColor = BrightCyan,
                                    borderColor = BorderNavy,
                                    enabled = true,
                                    selected = isSizeSelected
                                ),
                                modifier = Modifier.testTag("size_chip_$size")
                            )
                        }
                    }
                }

                Divider(color = BorderNavy)

                // Quantity & Add to Cart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quantity selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .background(SlateCard, RoundedCornerShape(24.dp))
                            .border(BorderStroke(1.dp, BorderNavy), RoundedCornerShape(24.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = BrightCyan)
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(
                            onClick = { if (quantity < product.stock) quantity++ },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = BrightCyan)
                        }
                    }

                    // Add button
                    Button(
                        onClick = {
                            if (product.stock > 0) {
                                viewModel.addToCart(product.id, quantity, selectedColor, selectedSize)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Added $quantity x ${product.name} to Cart")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightCyan,
                            contentColor = SpaceDark,
                            disabledContainerColor = SlateCard,
                            disabledContentColor = PaleSilver.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_to_cart_button"),
                        shape = RoundedCornerShape(24.dp),
                        enabled = product.stock > 0
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Text(
                                "ADD TO CART",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ==========================================
// SCREEN: SHOPPING CART
// ==========================================

@Composable
fun CartScreen(
    viewModel: ShopViewModel,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartUiState.collectAsState()
    val totalAmount by viewModel.cartTotal.collectAsState()

    val freeShippingLimit = 150.00
    val distanceToFreeShipping = freeShippingLimit - totalAmount

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Your Cart",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = IceWhite
        )

        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Empty Cart",
                    tint = PaleSilver.copy(alpha = 0.3f),
                    modifier = Modifier.size(96.dp)
                )
                Text(
                    text = "Your cart is empty",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add premium items from the boutique shop catalog to get started.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaleSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else {
            // Free Shipping Progress
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (distanceToFreeShipping > 0) "Free Shipping Progress" else "You unlocked Free Shipping!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (distanceToFreeShipping > 0) Color.White else BrightCyan
                        )
                        Icon(
                            imageVector = if (distanceToFreeShipping > 0) Icons.Default.LocalShipping else Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = if (distanceToFreeShipping > 0) PaleSilver else BrightCyan
                        )
                    }

                    if (distanceToFreeShipping > 0) {
                        val progress = (totalAmount / freeShippingLimit).toFloat()
                        LinearProgressIndicator(
                            progress = progress,
                            color = BrightCyan,
                            trackColor = SpaceDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = String.format("Add $%.2f more for Free Shipping", distanceToFreeShipping),
                            style = MaterialTheme.typography.bodySmall,
                            color = PaleSilver
                        )
                    } else {
                        LinearProgressIndicator(
                            progress = 1.0f,
                            color = BrightCyan,
                            trackColor = SpaceDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "Standard shipping fees are waived.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrightCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Cart Items list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { (product, cartItem) ->
                    CartItemCard(
                        product = product,
                        cartItem = cartItem,
                        onQuantityChange = { qty -> viewModel.updateCartQuantity(cartItem.id, qty) },
                        onDelete = { viewModel.deleteCartItem(cartItem.id) }
                    )
                }
            }

            // Summary Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = PaleSilver)
                        Text(String.format("$%.2f", totalAmount), color = Color.White)
                    }

                    val shippingFee = if (distanceToFreeShipping > 0) 15.00 else 0.00
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Shipping", color = PaleSilver)
                        Text(if (shippingFee == 0.00) "FREE" else String.format("$%.2f", shippingFee), color = if (shippingFee == 0.00) BrightCyan else Color.White)
                    }

                    Divider(color = BorderNavy, modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Total Amount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            String.format("$%.2f", totalAmount + shippingFee),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = BrightCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onCheckoutClick,
                        colors = ButtonDefaults.buttonColors(containerColor = BrightCyan, contentColor = SpaceDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("checkout_button"),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(
                            "PROCEED TO CHECKOUT",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    product: ProductEntity,
    cartItem: CartItemEntity,
    onQuantityChange: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cart_item_${cartItem.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, BorderNavy),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Graphic Card Representation
            ProductGraphic(
                gradientIndex = product.gradientColorIndex,
                category = product.category,
                modifier = Modifier.size(72.dp)
            )

            // Info Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${cartItem.selectedColor} • ${cartItem.selectedSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaleSilver
                )
                Text(
                    text = String.format("$%.2f", product.price),
                    style = MaterialTheme.typography.titleSmall,
                    color = BrightCyan,
                    fontWeight = FontWeight.Black
                )
            }

            // Controls Column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = HotPink)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(SpaceDark, RoundedCornerShape(16.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    IconButton(
                        onClick = { onQuantityChange(cartItem.quantity - 1) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = BrightCyan, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = cartItem.quantity.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { onQuantityChange(cartItem.quantity + 1) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", tint = BrightCyan, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: CHECKOUT
// ==========================================

@Composable
fun CheckoutScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartUiState by viewModel.cartUiState.collectAsState()
    val subtotal by viewModel.cartTotal.collectAsState()
    val userFunds by viewModel.userFunds.collectAsState()
    val shippingName by viewModel.shippingName.collectAsState()
    val shippingAddress by viewModel.shippingAddress.collectAsState()

    val shippingFee = if (subtotal >= 150.0) 0.0 else 15.0
    val grandTotal = subtotal + shippingFee
    val isFundSufficient = userFunds >= grandTotal

    var orderNote by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isCheckingOut by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Checkout Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("checkout_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SpaceDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = BrightCyan
                )
            )
        },
        containerColor = SpaceDark,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Checkout Progress Indicator
            Text(
                text = "Order Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cartUiState.forEach { (product, cartItem) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${cartItem.quantity}x ${product.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PaleSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = String.format("$%.2f", product.price * cartItem.quantity),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Divider(color = BorderNavy, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = PaleSilver)
                        Text(String.format("$%.2f", subtotal), color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Shipping Fee", color = PaleSilver)
                        Text(if (shippingFee == 0.0) "FREE" else String.format("$%.2f", shippingFee), color = if (shippingFee == 0.0) BrightCyan else Color.White)
                    }
                    Divider(color = BorderNavy, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Grand Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(String.format("$%.2f", grandTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = BrightCyan)
                    }
                }
            }

            // Wallet & Budget Check
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, if (isFundSufficient) BorderNavy else HotPink),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = BrightCyan)
                            Text("Virtual Credit Funds", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = String.format("$%.2f", userFunds),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    if (!isFundSufficient) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(Icons.Default.Error, contentDescription = "Alert", tint = HotPink, modifier = Modifier.size(16.dp))
                            Text(
                                text = String.format("Insufficient funds! You need $%.2f more.", grandTotal - userFunds),
                                style = MaterialTheme.typography.bodySmall,
                                color = HotPink,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { viewModel.topUpFunds(500.0) },
                            colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Quick Recharge Virtual $500", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Safe transaction secured with virtual playground tokens.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PaleSilver
                        )
                    }
                }
            }

            // Shipping destination
            Text(
                text = "Shipping Destination",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BrightCyan, modifier = Modifier.size(18.dp))
                        Text(text = shippingName, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(text = shippingAddress, style = MaterialTheme.typography.bodyMedium, color = PaleSilver)
                    Text(
                        text = "Edit shipping details in your Profile Tab if incorrect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrightCyan.copy(alpha = 0.7f)
                    )
                }
            }

            // Order Notes
            OutlinedTextField(
                value = orderNote,
                onValueChange = { orderNote = it },
                label = { Text("Special delivery instructions...", color = PaleSilver.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = PaleSilver,
                    focusedBorderColor = BrightCyan,
                    unfocusedBorderColor = BorderNavy,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 2
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (isFundSufficient && !isCheckingOut) {
                        isCheckingOut = true
                        scope.launch {
                            val result = viewModel.checkout(grandTotal)
                            isCheckingOut = false
                            if (result == CheckoutResult.Success) {
                                onOrderPlaced()
                            } else {
                                snackbarHostState.showSnackbar("Failed to place order. Try again.")
                            }
                        }
                    }
                },
                enabled = isFundSufficient && !isCheckingOut,
                colors = ButtonDefaults.buttonColors(containerColor = BrightCyan, contentColor = SpaceDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("place_order_button"),
                shape = RoundedCornerShape(27.dp)
            ) {
                if (isCheckingOut) {
                    CircularProgressIndicator(color = SpaceDark, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        "PLACE ORDER",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN: ORDER HISTORY
// ==========================================

@Composable
fun OrdersScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Order History",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = IceWhite
        )

        if (orders.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = "No Orders",
                    tint = PaleSilver.copy(alpha = 0.3f),
                    modifier = Modifier.size(96.dp)
                )
                Text(
                    text = "No orders found",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Once you place orders from the checkout page, they will show up here permanently.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaleSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(orders) { order ->
                    OrderCard(order = order, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    order: OrderEntity,
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var orderItems by remember { mutableStateOf<List<OrderItemEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()) }
    val dateString = dateFormat.format(Date(order.timestamp))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                expanded = !expanded
                if (expanded && orderItems.isEmpty()) {
                    scope.launch {
                        orderItems = viewModel.getItemsForOrder(order.id)
                    }
                }
            }
            .testTag("order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, BorderNavy),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "ORDER ID: #${order.id + 10000}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = BrightCyan
                    )
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall,
                        color = PaleSilver
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (order.status == "Processing") RoyalPurple.copy(alpha = 0.2f) else BrightCyan.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (order.status == "Processing") RoyalPurple else BrightCyan)
                ) {
                    Text(
                        text = order.status,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (order.status == "Processing") RoyalPurple else BrightCyan
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.itemsCount} premium items",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaleSilver
                )
                Text(
                    text = String.format("$%.2f", order.totalAmount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .background(SpaceDark, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Items Purchased:",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightCyan,
                        fontWeight = FontWeight.Bold
                    )
                    if (orderItems.isEmpty()) {
                        CircularProgressIndicator(color = BrightCyan, modifier = Modifier.size(16.dp))
                    } else {
                        orderItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.quantity}x ${item.productName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = String.format("$%.2f", item.productPrice * item.quantity),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PaleSilver,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: PROFILE & SETTINGS
// ==========================================

@Composable
fun ProfileScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val userFunds by viewModel.userFunds.collectAsState()
    val shippingName by viewModel.shippingName.collectAsState()
    val shippingAddress by viewModel.shippingAddress.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var nameInput by remember { mutableStateOf(shippingName) }
    var addressInput by remember { mutableStateOf(shippingAddress) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SpaceDark,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "User Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = IceWhite
            )

            // Avatar & Budget Info
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(ProductGradientBrush(0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (shippingName.isNotEmpty()) shippingName.take(2).uppercase() else "ME",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = SpaceDark
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = shippingName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Playground Premium Buyer",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrightCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Virtual balance top up
            Text(
                text = "Virtual Account Funds",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Playground Balance", color = PaleSilver)
                        Text(
                            text = String.format("$%.2f", userFunds),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = BrightCyan
                        )
                    }

                    Divider(color = BorderNavy)

                    Text(
                        text = "Quick top-up your virtual funds directly in the playground sandbox:",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaleSilver
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100.0, 500.0, 1000.0).forEach { amount ->
                            Button(
                                onClick = {
                                    viewModel.topUpFunds(amount)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Deposited virtual $${amount.toInt()} successfully!")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SpaceDark, contentColor = BrightCyan),
                                border = BorderStroke(1.dp, BorderNavy),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("topup_$amount")
                            ) {
                                Text(
                                    text = "+$${amount.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Shipping settings
            Text(
                text = "Shipping Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name", color = PaleSilver.copy(alpha = 0.5f)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = PaleSilver,
                            focusedBorderColor = BrightCyan,
                            unfocusedBorderColor = BorderNavy,
                            focusedContainerColor = SpaceDark,
                            unfocusedContainerColor = SpaceDark
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        label = { Text("Shipping Address", color = PaleSilver.copy(alpha = 0.5f)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = PaleSilver,
                            focusedBorderColor = BrightCyan,
                            unfocusedBorderColor = BorderNavy,
                            focusedContainerColor = SpaceDark,
                            unfocusedContainerColor = SpaceDark
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            if (nameInput.isNotBlank() && addressInput.isNotBlank()) {
                                viewModel.updateShippingDetails(nameInput, addressInput)
                                focusManager.clearFocus()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Shipping destination updated.")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrightCyan, contentColor = SpaceDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("save_profile_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SAVE SHIPPING DETAILS", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Stats
            Text(
                text = "Shopping Analytics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = orders.size.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = BrightCyan
                        )
                        Text("Orders Placed", style = MaterialTheme.typography.labelSmall, color = PaleSilver)
                    }
                    Divider(
                        color = BorderNavy,
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalSpent = orders.sumOf { it.totalAmount }
                        Text(
                            text = String.format("$%.0f", totalSpent),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = RoyalPurple
                        )
                        Text("Total Outlay", style = MaterialTheme.typography.labelSmall, color = PaleSilver)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
