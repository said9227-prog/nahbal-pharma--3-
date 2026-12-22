package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Products
    @Query("SELECT * FROM products ORDER BY updatedAt DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("SELECT * FROM products WHERE tradeNameEn LIKE '%' || :query || '%' OR tradeNameAr LIKE '%' || :query || '%' OR scientificNameEn LIKE '%' || :query || '%' OR scientificNameAr LIKE '%' || :query || '%' OR manufacturer LIKE '%' || :query || '%' OR countryOfOrigin LIKE '%' || :query || '%' OR strength LIKE '%' || :query || '%'")
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    // Suppliers
    @Query("SELECT * FROM suppliers ORDER BY nameEn ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getSupplierById(id: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Delete
    suspend fun deleteSupplier(supplier: SupplierEntity)

    // Price Offers
    @Query("SELECT * FROM price_offers ORDER BY offerDate DESC")
    fun getAllPriceOffers(): Flow<List<PriceOfferEntity>>

    @Query("SELECT * FROM price_offers WHERE productId = :productId ORDER BY price ASC")
    fun getOffersForProduct(productId: Long): Flow<List<PriceOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceOffer(offer: PriceOfferEntity): Long

    @Delete
    suspend fun deletePriceOffer(offer: PriceOfferEntity)

    // Price History
    @Query("SELECT * FROM price_history WHERE productId = :productId AND supplierId = :supplierId ORDER BY recordedAt ASC")
    fun getPriceHistory(productId: Long, supplierId: Long): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(history: PriceHistoryEntity): Long

    // Tenders
    @Query("SELECT * FROM tender_projects ORDER BY deadlineDate ASC")
    fun getAllTenders(): Flow<List<TenderProjectEntity>>

    @Query("SELECT * FROM tender_projects WHERE id = :id")
    suspend fun getTenderById(id: Long): TenderProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTender(tender: TenderProjectEntity): Long

    @Update
    suspend fun updateTender(tender: TenderProjectEntity)

    @Delete
    suspend fun deleteTender(tender: TenderProjectEntity)

    // Tender Items
    @Query("SELECT * FROM tender_items WHERE tenderId = :tenderId")
    fun getItemsForTender(tenderId: Long): Flow<List<TenderItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenderItem(item: TenderItemEntity): Long

    @Update
    suspend fun updateTenderItem(item: TenderItemEntity)

    @Delete
    suspend fun deleteTenderItem(item: TenderItemEntity)

    // Settings
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSettingEntity>>

    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingEntity)

    // AI Providers
    @Query("SELECT * FROM ai_providers ORDER BY isDefault DESC")
    fun getAllAiProviders(): Flow<List<AiProviderEntity>>

    @Query("SELECT * FROM ai_providers WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultAiProvider(): AiProviderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiProvider(provider: AiProviderEntity): Long

    @Update
    suspend fun updateAiProvider(provider: AiProviderEntity)

    @Delete
    suspend fun deleteAiProvider(provider: AiProviderEntity)
}
