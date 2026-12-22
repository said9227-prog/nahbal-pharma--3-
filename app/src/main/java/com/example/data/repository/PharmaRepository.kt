package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

class PharmaRepository(private val dao: AppDao) {
    // Products
    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    suspend fun getProductById(id: Long) = dao.getProductById(id)
    suspend fun insertProduct(product: ProductEntity) = dao.insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)
    fun searchProducts(query: String) = dao.searchProducts(query)

    // Suppliers
    val allSuppliers: Flow<List<SupplierEntity>> = dao.getAllSuppliers()
    suspend fun getSupplierById(id: Long) = dao.getSupplierById(id)
    suspend fun insertSupplier(supplier: SupplierEntity) = dao.insertSupplier(supplier)
    suspend fun updateSupplier(supplier: SupplierEntity) = dao.updateSupplier(supplier)
    suspend fun deleteSupplier(supplier: SupplierEntity) = dao.deleteSupplier(supplier)

    // Price Offers
    val allPriceOffers: Flow<List<PriceOfferEntity>> = dao.getAllPriceOffers()
    fun getOffersForProduct(productId: Long) = dao.getOffersForProduct(productId)
    suspend fun insertPriceOffer(offer: PriceOfferEntity) = dao.insertPriceOffer(offer).also {
        dao.insertPriceHistory(
            PriceHistoryEntity(
                productId = offer.productId,
                supplierId = offer.supplierId,
                price = offer.price,
                currency = offer.currency
            )
        )
    }
    suspend fun deletePriceOffer(offer: PriceOfferEntity) = dao.deletePriceOffer(offer)

    // Price History
    fun getPriceHistory(productId: Long, supplierId: Long) = dao.getPriceHistory(productId, supplierId)

    // Tenders
    val allTenders: Flow<List<TenderProjectEntity>> = dao.getAllTenders()
    suspend fun getTenderById(id: Long) = dao.getTenderById(id)
    suspend fun insertTender(tender: TenderProjectEntity) = dao.insertTender(tender)
    suspend fun updateTender(tender: TenderProjectEntity) = dao.updateTender(tender)
    suspend fun deleteTender(tender: TenderProjectEntity) = dao.deleteTender(tender)

    // Tender Items
    fun getItemsForTender(tenderId: Long) = dao.getItemsForTender(tenderId)
    suspend fun insertTenderItem(item: TenderItemEntity) = dao.insertTenderItem(item)
    suspend fun updateTenderItem(item: TenderItemEntity) = dao.updateTenderItem(item)
    suspend fun deleteTenderItem(item: TenderItemEntity) = dao.deleteTenderItem(item)

    // Settings
    val allSettings: Flow<List<AppSettingEntity>> = dao.getAllSettings()
    suspend fun getSetting(key: String) = dao.getSetting(key)
    suspend fun setSetting(key: String, value: String) = dao.setSetting(AppSettingEntity(key, value))
}
