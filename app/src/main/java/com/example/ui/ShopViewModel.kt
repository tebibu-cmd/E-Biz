package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ShopDatabase.getDatabase(application)
    private val repository = ShopRepository(database)

    // UI state for search & category filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Combined filtered products list
    val products: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _searchQuery,
        _selectedCategory
    ) { allProds, query, category ->
        var list = allProds
        if (category != "All") {
            list = list.filter { it.category == category }
        }
        if (query.isNotBlank()) {
            list = list.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.description.contains(query, ignoreCase = true) 
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All available categories
    val categories: StateFlow<List<String>> = repository.allProducts
        .map { list -> listOf("All") + list.map { it.category }.distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    // Shopping Cart Items paired with Product Information
    val cartUiState: StateFlow<List<Pair<ProductEntity, CartItemEntity>>> = combine(
        repository.cartItems,
        repository.allProducts
    ) { cartItems, allProds ->
        cartItems.mapNotNull { cartItem ->
            val product = allProds.find { it.id == cartItem.productId }
            if (product != null) Pair(product, cartItem) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total cost in cart
    val cartTotal: StateFlow<Double> = cartUiState.map { items ->
        items.sumOf { (product, cartItem) -> product.price * cartItem.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // History of placed orders
    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated user profile state with funds!
    private val _userFunds = MutableStateFlow(1250.00) // Starting budget
    val userFunds: StateFlow<Double> = _userFunds.asStateFlow()

    private val _shippingName = MutableStateFlow("Muluneh Solomon")
    val shippingName: StateFlow<String> = _shippingName.asStateFlow()

    private val _shippingAddress = MutableStateFlow("123 Silicon Boulevard, Apt 4B")
    val shippingAddress: StateFlow<String> = _shippingAddress.asStateFlow()

    init {
        viewModelScope.launch {
            // Populate database on startup if empty
            repository.prepopulateProductsIfNeeded()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addToCart(productId: Int, quantity: Int, color: String, size: String) {
        viewModelScope.launch {
            repository.addToCart(productId, quantity, color, size)
        }
    }

    fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
        }
    }

    fun deleteCartItem(cartItemId: Int) {
        viewModelScope.launch {
            repository.deleteCartItem(cartItemId)
        }
    }

    fun topUpFunds(amount: Double) {
        _userFunds.value += amount
    }

    fun updateShippingDetails(name: String, address: String) {
        _shippingName.value = name
        _shippingAddress.value = address
    }

    // Attempt checkout
    suspend fun checkout(totalAmount: Double): CheckoutResult {
        if (_userFunds.value < totalAmount) {
            return CheckoutResult.InsufficientFunds
        }
        
        val items = cartUiState.value
        if (items.isEmpty()) {
            return CheckoutResult.EmptyCart
        }

        val success = repository.checkoutCart(totalAmount, items)
        return if (success) {
            _userFunds.value -= totalAmount
            CheckoutResult.Success
        } else {
            CheckoutResult.Error
        }
    }

    // Retrieve order items
    suspend fun getItemsForOrder(orderId: Int): List<OrderItemEntity> {
        return repository.getItemsForOrder(orderId)
    }
}

sealed interface CheckoutResult {
    object Success : CheckoutResult
    object InsufficientFunds : CheckoutResult
    object EmptyCart : CheckoutResult
    object Error : CheckoutResult
}
