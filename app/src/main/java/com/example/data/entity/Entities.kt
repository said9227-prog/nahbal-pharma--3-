package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val imageUri: String? = null,
    val tradeNameAr: String,
    val tradeNameEn: String,
    val scientificNameAr: String,
    val scientificNameEn: String,
    val strength: String,
    val dosageForm: String,
    val packSize: String,
    val unit: String,
    val description: String,
    val category: String,
    val manufacturer: String,
    val countryOfOrigin: String,
    val brandName: String,
    val registrationNo: String,
    val qualityCertificates: String,
    val minRequiredShelfLifeMonths: Int = 18,
    val productionDate: Long? = null,
    val expiryDate: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameAr: String,
    val nameEn: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val address: String,
    val contactPerson: String,
    val notes: String,
    val documentsJson: String = "[]"
)

@Entity(tableName = "price_offers")
data class PriceOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val supplierId: Long,
    val price: Double,
    val currency: String = "USD",
    val offerDate: Long = System.currentTimeMillis(),
    val expiryDate: Long,
    val availableQty: Int,
    val supplyDurationDays: Int,
    val paymentTerms: String,
    val countryOfOrigin: String,
    val manufacturer: String,
    val shelfLifeExpiryDate: Long? = null,
    val notes: String,
    val offerImageUri: String? = null,
    val offerPdfUri: String? = null
)

@Entity(tableName = "price_history")
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val supplierId: Long,
    val price: Double,
    val currency: String = "USD",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tender_projects")
data class TenderProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val organizationName: String,
    val tenderNumber: String,
    val announcementDate: Long = System.currentTimeMillis(),
    val deadlineDate: Long,
    val currency: String = "USD",
    val supplyTerms: String,
    val documentsJson: String = "[]",
    val notes: String,
    val status: String = "Active"
)

@Entity(tableName = "tender_items")
data class TenderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tenderId: Long,
    val productId: Long? = null,
    val itemNameOrSearch: String,
    val strength: String,
    val dosageForm: String,
    val quantity: Int,
    val unit: String,
    val requiredCountryOfOrigin: String? = null,
    val acceptedManufacturer: String? = null,
    val requiredQualityCerts: String? = null,
    val minRemainingShelfLifeMonths: Int = 18,
    val packagingTerms: String? = null
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "ai_providers")
data class AiProviderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val modelId: String,
    val apiFormat: String = "OpenAI", // OpenAI, Gemini, Anthropic, DeepSeek, Ollama, etc.
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1000,
    val isDefault: Boolean = false
)
