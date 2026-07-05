package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ShopRepository(private val database: ShopDatabase) {
    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val orderDao = database.orderDao()

    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return productDao.getProductsByCategory(category)
    }

    suspend fun getProductById(id: Int): ProductEntity? {
        return productDao.getProductById(id)
    }

    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()

    suspend fun addToCart(productId: Int, quantity: Int, color: String, size: String) {
        // Check if item already exists in cart with same color and size
        val existingItems = cartDao.getCartItems().first()
        val existing = existingItems.find { 
            it.productId == productId && it.selectedColor == color && it.selectedSize == size 
        }
        if (existing != null) {
            cartDao.insertOrUpdate(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cartDao.insertOrUpdate(CartItemEntity(productId = productId, quantity = quantity, selectedColor = color, selectedSize = size))
        }
    }

    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteItem(cartItemId)
        } else {
            cartDao.updateQuantity(cartItemId, quantity)
        }
    }

    suspend fun deleteCartItem(cartItemId: Int) {
        cartDao.deleteItem(cartItemId)
    }

    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    suspend fun getItemsForOrder(orderId: Int): List<OrderItemEntity> {
        return orderDao.getItemsForOrder(orderId)
    }

    suspend fun checkoutCart(totalAmount: Double, items: List<Pair<ProductEntity, CartItemEntity>>): Boolean {
        if (items.isEmpty()) return false
        
        // 1. Create order
        val order = OrderEntity(
            totalAmount = totalAmount,
            itemsCount = items.sumOf { it.second.quantity }
        )
        val orderId = orderDao.insertOrder(order).toInt()

        // 2. Map to order items
        val orderItems = items.map { (product, cartItem) ->
            OrderItemEntity(
                orderId = orderId,
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                quantity = cartItem.quantity
            )
        }
        orderDao.insertOrderItems(orderItems)

        // 3. Clear cart
        cartDao.clearCart()
        return true
    }

    suspend fun prepopulateProductsIfNeeded() {
        val currentProducts = productDao.getAllProducts().first()
        if (currentProducts.isEmpty()) {
            val mockProducts = listOf(
                ProductEntity(
                    name = "Apex ANC Wireless Headphones",
                    description = "Immerse yourself in flawless high-fidelity audio. Features hybrid active noise cancellation, ambient awareness, ultra-plush memory foam cups, and an exceptional 45-hour battery life with fast charge support.",
                    category = "Electronics",
                    price = 189.99,
                    rating = 4.8f,
                    stock = 15,
                    isFeatured = true,
                    gradientColorIndex = 0
                ),
                ProductEntity(
                    name = "Quantum Smart Watch Pro",
                    description = "Your ultimate lifestyle and wellness partner. Features a breathtaking 1.4-inch circular sapphire OLED display, dual-band real-time GPS tracking, heart-rate variability diagnostics, blood oxygen tracking, and 100+ sport modes.",
                    category = "Electronics",
                    price = 249.50,
                    rating = 4.7f,
                    stock = 8,
                    isFeatured = true,
                    gradientColorIndex = 1
                ),
                ProductEntity(
                    name = "AeroBook Pro 14",
                    description = "Ultra-premium performance packaged into a featherlight 1.2kg unibody aluminum chassis. Powered by an 8-core processor, 16GB of unified memory, a gorgeous 3K Liquid Retina display, and quiet vapor chamber cooling.",
                    category = "Electronics",
                    price = 999.00,
                    rating = 4.9f,
                    stock = 5,
                    isFeatured = false,
                    gradientColorIndex = 2
                ),
                ProductEntity(
                    name = "Sonic Bounce Athletics",
                    description = "Engineered for record-breaking speed and daily comfort. Featuring proprietary responsive nitrogen-infused foam midsole technology, engineered knit breathability, and high-traction carbon rubber outsoles.",
                    category = "Footwear",
                    price = 120.00,
                    rating = 4.6f,
                    stock = 25,
                    isFeatured = true,
                    gradientColorIndex = 3
                ),
                ProductEntity(
                    name = "Nomad All-Weather Boots",
                    description = "Rugged sophistication built to survive the elements. Handcrafted with top-grain waterproof leather, a sealed inner bootie, warm fleece lining, and deep-lugged Vibram rubber soles for unyielding grip.",
                    category = "Footwear",
                    price = 165.00,
                    rating = 4.5f,
                    stock = 12,
                    isFeatured = false,
                    gradientColorIndex = 4
                ),
                ProductEntity(
                    name = "Premium Merino Wool Hoodie",
                    description = "The pinnacle of casual apparel comfort. Spun from 100% fine Merino wool for natural temperature regulation, odor resistance, and standard luxury softness. Designed with a structured, tailored, elegant drape.",
                    category = "Clothing",
                    price = 85.00,
                    rating = 4.7f,
                    stock = 30,
                    isFeatured = true,
                    gradientColorIndex = 0
                ),
                ProductEntity(
                    name = "AeroVent Athletic Jacket",
                    description = "Featherlight, wind-resistant outer shell for high-intensity training. Features laser-cut underarm ventilation panels, smart reflective safety stripes, and secure zippered phone pockets.",
                    category = "Clothing",
                    price = 75.00,
                    rating = 4.4f,
                    stock = 18,
                    isFeatured = false,
                    gradientColorIndex = 3
                ),
                ProductEntity(
                    name = "MagSafe Leather Shield Wallet",
                    description = "Sleek magnetic wallet crafted from premium French leather. Integrates strong shielded magnets to snap securely onto your phone, plus full RFID blocking shielding and space for three cards.",
                    category = "Accessories",
                    price = 45.00,
                    rating = 4.5f,
                    stock = 40,
                    isFeatured = false,
                    gradientColorIndex = 4
                ),
                ProductEntity(
                    name = "LuxCarbon Tech Backpack",
                    description = "Sleek travel companion featuring a water-resistant ballistic carbon weave shell. Features a flat-lay 16-inch laptop pocket, hidden passport compartment, custom ergonomic shoulder padding, and smart luggage strap.",
                    category = "Accessories",
                    price = 135.00,
                    rating = 4.8f,
                    stock = 10,
                    isFeatured = true,
                    gradientColorIndex = 1
                )
            )
            productDao.insertProducts(mockProducts)
        }
    }
}
