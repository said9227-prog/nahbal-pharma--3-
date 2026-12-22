package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AppDao
import com.example.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        SupplierEntity::class,
        PriceOfferEntity::class,
        PriceHistoryEntity::class,
        TenderProjectEntity::class,
        TenderItemEntity::class,
        AppSettingEntity::class,
        AiProviderEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE tender_items ADD COLUMN productId INTEGER")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nahbal_pharma.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.appDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: AppDao) {
                // 1. Suppliers
                val sup1Id = dao.insertSupplier(
                    SupplierEntity(
                        nameAr = "الأسدين فارما",
                        nameEn = "Al-Assadein Pharma",
                        phone = "+967 1 234567",
                        whatsapp = "+967 711223344",
                        email = "info@alassadein-pharma.com",
                        address = "Sana'a, Medical Zone, Republic of Yemen",
                        contactPerson = "Dr. Tariq Al-Assadein",
                        notes = "Leading supplier for antibiotics and IV solutions."
                    )
                )

                val sup2Id = dao.insertSupplier(
                    SupplierEntity(
                        nameAr = "مؤسسة إرام الطبية للاستيراد",
                        nameEn = "Eram Medical Import",
                        phone = "+967 1 765432",
                        whatsapp = "+967 777889900",
                        email = "contact@eram-medical.com",
                        address = "Aden, Main Commercial Street, Republic of Yemen",
                        contactPerson = "Mr. Salem Eram",
                        notes = "Specialized in nutritional supplements and tablets."
                    )
                )

                // 2. Products (All 8 requested items)
                val now = System.currentTimeMillis()
                val oneYearLater = now + 365L * 24 * 3600 * 1000L
                val twoYearsLater = now + 730L * 24 * 3600 * 1000L

                val p1 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "سيفرياتك ١ جرام",
                        tradeNameEn = "CEFTRIATEC 1g",
                        scientificNameAr = "سيفرياكسون",
                        scientificNameEn = "Ceftriaxone Sodium",
                        strength = "1g",
                        dosageForm = "Vial",
                        packSize = "10 Vials",
                        unit = "Box",
                        description = "Broad-spectrum cephalosporin antibiotic injection.",
                        category = "Antibiotics",
                        manufacturer = "COTEC",
                        countryOfOrigin = "الهند (India)",
                        brandName = "CEFTRIATEC",
                        registrationNo = "REG-2024-001",
                        qualityCertificates = "WHO-GMP, ISO 9001",
                        minRequiredShelfLifeMonths = 18,
                        productionDate = now,
                        expiryDate = twoYearsLater
                    )
                )

                val p2 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "كوسيد ٢٠",
                        tradeNameEn = "COCID-20",
                        scientificNameAr = "سيفودوكزيم",
                        scientificNameEn = "Cefpodoxime Proxetil",
                        strength = "200mg",
                        dosageForm = "Tablet",
                        packSize = "20 Tablets",
                        unit = "Pack",
                        description = "Oral third-generation cephalosporin antibiotic.",
                        category = "Antibiotics",
                        manufacturer = "COTEC",
                        countryOfOrigin = "الهند (India)",
                        brandName = "COCID",
                        registrationNo = "REG-2024-002",
                        qualityCertificates = "GMP",
                        minRequiredShelfLifeMonths = 12,
                        productionDate = now,
                        expiryDate = oneYearLater
                    )
                )

                val p3 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "كوتكالم قطرة أذن",
                        tradeNameEn = "COTCALM Ear Drops",
                        scientificNameAr = "محلول قطرة أذن ملطف ومضاد",
                        scientificNameEn = "Ear Drops Solution",
                        strength = "15ml",
                        dosageForm = "Drops",
                        packSize = "1 Bottle",
                        unit = "Bottle",
                        description = "Ear drops for soothing and anti-inflammatory care.",
                        category = "ENT",
                        manufacturer = "AL-ASSADEIN",
                        countryOfOrigin = "الهند (India)",
                        brandName = "COTCALM",
                        registrationNo = "REG-2024-003",
                        qualityCertificates = "ISO 13485",
                        minRequiredShelfLifeMonths = 24,
                        productionDate = now,
                        expiryDate = twoYearsLater
                    )
                )

                val p4 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "كوتيلا كانيولا وريدية",
                        tradeNameEn = "Cotequila I.V. Cannula",
                        scientificNameAr = "كانولا وريدية مع حقن",
                        scientificNameEn = "I.V. Cannula G20 with Injection Port",
                        strength = "G20",
                        dosageForm = "Cannula",
                        packSize = "50 Pieces",
                        unit = "Box",
                        description = "Sterile single-use peripheral venous catheter with wings.",
                        category = "Medical Consumables",
                        manufacturer = "Medivac",
                        countryOfOrigin = "الهند (India)",
                        brandName = "Cotequila",
                        registrationNo = "REG-2024-004",
                        qualityCertificates = "CE, ISO 13485",
                        minRequiredShelfLifeMonths = 36,
                        productionDate = now,
                        expiryDate = twoYearsLater + 365L * 24 * 3600 * 1000L
                    )
                )

                val p5 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "محلول وريدي (D5 / DNS / NS / RL)",
                        tradeNameEn = "IV Fluids D5 / DNS / NS / RL",
                        scientificNameAr = "محاليل وريدية معقمة",
                        scientificNameEn = "Intravenous Infusion Solutions",
                        strength = "500ml",
                        dosageForm = "Infusion Bottle",
                        packSize = "500 ml",
                        unit = "Bottle",
                        description = "Sterile intravenous infusion solutions for fluid and electrolyte replacement.",
                        category = "I.V. Fluids",
                        manufacturer = "AL-ASSADEIN",
                        countryOfOrigin = "الهند (India)",
                        brandName = "Assadein Infusions",
                        registrationNo = "REG-2024-005",
                        qualityCertificates = "WHO-GMP",
                        minRequiredShelfLifeMonths = 18,
                        productionDate = now,
                        expiryDate = twoYearsLater
                    )
                )

                val p6 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "بانتوبرازول ٤٠ ملغ حقن",
                        tradeNameEn = "PANTOPRAZOLE 40mg Injection",
                        scientificNameAr = "بانتوبرازول صوديوم",
                        scientificNameEn = "Pantoprazole Sodium",
                        strength = "40mg",
                        dosageForm = "Vial / Injection",
                        packSize = "1 Vial",
                        unit = "Vial",
                        description = "Proton pump inhibitor for intravenous administration.",
                        category = "Gastrointestinal",
                        manufacturer = "COTEC",
                        countryOfOrigin = "الهند (India)",
                        brandName = "PANTOPRAZOLE",
                        registrationNo = "REG-2024-006",
                        qualityCertificates = "GMP",
                        minRequiredShelfLifeMonths = 18,
                        productionDate = now,
                        expiryDate = twoYearsLater
                    )
                )

                val p7 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "هايدروتك ١٠٠ ملغ",
                        tradeNameEn = "HYDROTEC 100mg",
                        scientificNameAr = "هيدروكلوروثيازيد",
                        scientificNameEn = "Hydrochlorothiazide",
                        strength = "100mg",
                        dosageForm = "Tablet",
                        packSize = "30 Tablets",
                        unit = "Pack",
                        description = "Diuretic medication for hypertension and edema.",
                        category = "Cardiovascular",
                        manufacturer = "COTEC",
                        countryOfOrigin = "الهند (India)",
                        brandName = "HYDROTEC",
                        registrationNo = "REG-2024-007",
                        qualityCertificates = "GMP",
                        minRequiredShelfLifeMonths = 24,
                        productionDate = now,
                        expiryDate = twoYearsLater
                    )
                )

                val p8 = dao.insertProduct(
                    ProductEntity(
                        tradeNameAr = "حمض الفوليك ٤٠٠ ميكروغرام",
                        tradeNameEn = "Folic Acid 400µg",
                        scientificNameAr = "حمض الفوليك (فيتامين ب٩)",
                        scientificNameEn = "Folic Acid 400µg",
                        strength = "400µg",
                        dosageForm = "Tablet",
                        packSize = "60 Tablets",
                        unit = "Bottle",
                        description = "Essential vitamin supplement for prenatal and general health.",
                        category = "Vitamins & Supplements",
                        manufacturer = "غير محدد (Unspecified)",
                        countryOfOrigin = "غير محدد (Unspecified)",
                        brandName = "Folic Acid",
                        registrationNo = "",
                        qualityCertificates = "",
                        minRequiredShelfLifeMonths = 18,
                        productionDate = null,
                        expiryDate = null
                    )
                )

                // 3. Initial Price Offers
                dao.insertPriceOffer(
                    PriceOfferEntity(
                        productId = p1,
                        supplierId = sup1Id,
                        price = 1200.0,
                        currency = "YER",
                        offerDate = now,
                        expiryDate = oneYearLater,
                        availableQty = 5000,
                        supplyDurationDays = 7,
                        paymentTerms = "LC 30 Days",
                        countryOfOrigin = "الهند (India)",
                        manufacturer = "COTEC",
                        shelfLifeExpiryDate = twoYearsLater,
                        notes = "Special humanitarian tender price."
                    )
                )

                dao.insertPriceOffer(
                    PriceOfferEntity(
                        productId = p8,
                        supplierId = sup2Id,
                        price = 1150.0,
                        currency = "YER",
                        offerDate = now,
                        expiryDate = oneYearLater,
                        availableQty = 10000,
                        supplyDurationDays = 10,
                        paymentTerms = "Cash Against Documents",
                        countryOfOrigin = "غير محدد",
                        manufacturer = "غير محدد",
                        shelfLifeExpiryDate = null,
                        notes = "High quality bottled folic acid."
                    )
                )

                // 4. Default AI Providers (OpenAI Compatible, Gemini, DeepSeek, Anthropic, Ollama)
                dao.insertAiProvider(
                    AiProviderEntity(
                        name = "OpenAI GPT-4o",
                        baseUrl = "https://api.openai.com/v1",
                        apiKey = "",
                        modelId = "gpt-4o",
                        apiFormat = "OpenAI",
                        temperature = 0.7f,
                        maxTokens = 1500,
                        isDefault = true
                    )
                )
                dao.insertAiProvider(
                    AiProviderEntity(
                        name = "Google Gemini Pro",
                        baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai",
                        apiKey = "",
                        modelId = "gemini-2.5-flash",
                        apiFormat = "OpenAI",
                        temperature = 0.7f,
                        maxTokens = 1500,
                        isDefault = false
                    )
                )
                dao.insertAiProvider(
                    AiProviderEntity(
                        name = "DeepSeek Chat",
                        baseUrl = "https://api.deepseek.com/v1",
                        apiKey = "",
                        modelId = "deepseek-chat",
                        apiFormat = "OpenAI",
                        temperature = 0.7f,
                        maxTokens = 1500,
                        isDefault = false
                    )
                )
                dao.insertAiProvider(
                    AiProviderEntity(
                        name = "Ollama Local (Llama 3)",
                        baseUrl = "http://localhost:11434/v1",
                        apiKey = "ollama",
                        modelId = "llama3",
                        apiFormat = "OpenAI",
                        temperature = 0.7f,
                        maxTokens = 1500,
                        isDefault = false
                    )
                )

                // 5. Default Settings (Light mode default)
                dao.setSetting(AppSettingEntity("language", "ar"))
                dao.setSetting(AppSettingEntity("dark_mode", "false"))
                dao.setSetting(AppSettingEntity("default_currency", "YER"))
            }
        }
    }
}
