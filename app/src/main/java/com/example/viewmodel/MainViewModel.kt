package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiService
import com.example.data.database.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.PharmaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TenderMatchResult(
    val tenderItem: TenderItemEntity,
    val matchedProduct: ProductEntity?,
    val matchedOffer: PriceOfferEntity?,
    val matchedSupplier: SupplierEntity?,
    val status: MatchStatus,
    val reason: String
)

enum class MatchStatus { GREEN, YELLOW, RED }

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PharmaRepository
    private val dao = AppDatabase.getDatabase(application).appDao()

    init {
        repository = PharmaRepository(dao)
    }

    // Search query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Country filter state (lens)
    private val _countryFilter = MutableStateFlow("")
    val countryFilter: StateFlow<String> = _countryFilter.asStateFlow()

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = combine(_searchQuery, _countryFilter) { query, country ->
        Pair(query, country)
    }
        .debounce(250)
        .flatMapLatest { (query, country) ->
            if (query.isBlank() && country.isBlank()) {
                repository.allProducts
            } else {
                repository.searchProducts(query).map { list ->
                    if (country.isBlank()) list else list.filter { it.countryOfOrigin.contains(country, ignoreCase = true) }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppliers: StateFlow<List<SupplierEntity>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priceOffers: StateFlow<List<PriceOfferEntity>> = repository.allPriceOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tenders: StateFlow<List<TenderProjectEntity>> = repository.allTenders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<List<AppSettingEntity>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiProviders: Flow<List<AiProviderEntity>> = dao.getAllAiProviders()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCountryFilter(country: String) {
        _countryFilter.value = country
    }

    // Product actions
    fun addProduct(product: ProductEntity) = viewModelScope.launch {
        repository.insertProduct(product)
    }
    fun updateProduct(product: ProductEntity) = viewModelScope.launch {
        repository.updateProduct(product)
    }
    fun deleteProduct(product: ProductEntity) = viewModelScope.launch {
        repository.deleteProduct(product)
    }

    // Supplier actions
    fun addSupplier(supplier: SupplierEntity) = viewModelScope.launch {
        repository.insertSupplier(supplier)
    }
    fun updateSupplier(supplier: SupplierEntity) = viewModelScope.launch {
        repository.updateSupplier(supplier)
    }
    fun deleteSupplier(supplier: SupplierEntity) = viewModelScope.launch {
        repository.deleteSupplier(supplier)
    }

    // Price offer actions
    fun addPriceOffer(offer: PriceOfferEntity) = viewModelScope.launch {
        repository.insertPriceOffer(offer)
    }
    fun deletePriceOffer(offer: PriceOfferEntity) = viewModelScope.launch {
        repository.deletePriceOffer(offer)
    }
    fun getOffersForProduct(productId: Long) = repository.getOffersForProduct(productId)
    fun getPriceHistory(productId: Long, supplierId: Long) = repository.getPriceHistory(productId, supplierId)

    // Tender actions
    fun addTender(tender: TenderProjectEntity) = viewModelScope.launch {
        repository.insertTender(tender)
    }
    fun updateTender(tender: TenderProjectEntity) = viewModelScope.launch {
        repository.updateTender(tender)
    }
    fun deleteTender(tender: TenderProjectEntity) = viewModelScope.launch {
        repository.deleteTender(tender)
    }
    fun getItemsForTender(tenderId: Long) = repository.getItemsForTender(tenderId)
    fun addTenderItem(item: TenderItemEntity) = viewModelScope.launch {
        repository.insertTenderItem(item)
    }
    fun updateTenderItem(item: TenderItemEntity) = viewModelScope.launch {
        repository.updateTenderItem(item)
    }
    fun deleteTenderItem(item: TenderItemEntity) = viewModelScope.launch {
        repository.deleteTenderItem(item)
    }

    // Settings
    fun updateSetting(key: String, value: String) = viewModelScope.launch {
        repository.setSetting(key, value)
    }

    // AI Providers actions
    suspend fun saveAiProvider(provider: AiProviderEntity) {
        if (provider.isDefault) {
            // Unset previous default
            val current = aiProviders.first()
            current.forEach { p ->
                if (p.isDefault && p.id != provider.id) {
                    dao.updateAiProvider(p.copy(isDefault = false))
                }
            }
        }
        dao.insertAiProvider(provider)
    }

    suspend fun deleteAiProvider(provider: AiProviderEntity) {
        dao.deleteAiProvider(provider)
    }

    suspend fun setDefaultAiProvider(provider: AiProviderEntity) {
        val current = aiProviders.first()
        current.forEach { p ->
            dao.updateAiProvider(p.copy(isDefault = (p.id == provider.id)))
        }
    }

    suspend fun queryAiAssistant(userPrompt: String): String {
        val defaultProvider = dao.getDefaultAiProvider() ?: aiProviders.first().firstOrNull()
        if (defaultProvider == null) {
            return "لم يتم إعداد أي مزود ذكاء اصطناعي. يرجى إضافته من إعدادات الذكاء الاصطناعي."
        }
        val prods = products.first()
        val sups = suppliers.first()
        val offrs = priceOffers.first()

        return AiService.queryAiWithContext(defaultProvider, userPrompt, prods, sups, offrs)
    }

    // Shelf-life calculation helper
    fun calculateShelfLifeStatus(expiryDate: Long?, minRequiredMonths: Int): Triple<MatchStatus, String, Long> {
        if (expiryDate == null) return Triple(MatchStatus.RED, "No expiry date available", 0L)
        val currentTime = System.currentTimeMillis()
        val diffMillis = expiryDate - currentTime
        val remainingMonths = diffMillis / (30L * 24 * 3600 * 1000L)
        return when {
            remainingMonths >= minRequiredMonths -> Triple(MatchStatus.GREEN, "Valid: $remainingMonths months remaining", remainingMonths)
            remainingMonths > 0 -> Triple(MatchStatus.YELLOW, "Warning: Only $remainingMonths months remaining (Required: $minRequiredMonths)", remainingMonths)
            else -> Triple(MatchStatus.RED, "Expired or insufficient shelf life", remainingMonths)
        }
    }
}
