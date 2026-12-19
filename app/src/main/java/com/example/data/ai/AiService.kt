package com.example.data.ai

import com.example.data.entity.AiProviderEntity
import com.example.data.entity.ProductEntity
import com.example.data.entity.SupplierEntity
import com.example.data.entity.PriceOfferEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun queryAiWithContext(
        provider: AiProviderEntity,
        userPrompt: String,
        products: List<ProductEntity>,
        suppliers: List<SupplierEntity>,
        offers: List<PriceOfferEntity>
    ): String = withContext(Dispatchers.IO) {
        try {
            // Build Database Context (RAG)
            val dbContextBuilder = StringBuilder()
            dbContextBuilder.append("You are an expert AI assistant for Nahbal Pharma – Medical Supplier Manager system. You have full awareness of the following local database records:\n\n")
            
            dbContextBuilder.append("--- PRODUCTS (${products.size}) ---\n")
            products.forEach { p ->
                dbContextBuilder.append("- ID: ${p.id}, Trade: ${p.tradeNameAr} / ${p.tradeNameEn}, Scientific: ${p.scientificNameAr} / ${p.scientificNameEn}, Strength: ${p.strength}, Form: ${p.dosageForm}, Pack: ${p.packSize}, Manufacturer: ${p.manufacturer}, Origin: ${p.countryOfOrigin}, Category: ${p.category}\n")
            }

            dbContextBuilder.append("\n--- SUPPLIERS (${suppliers.size}) ---\n")
            suppliers.forEach { s ->
                dbContextBuilder.append("- ID: ${s.id}, Name: ${s.nameAr} / ${s.nameEn}, Contact: ${s.contactPerson}, Phone: ${s.phone}, WhatsApp: ${s.whatsapp}, Address: ${s.address}\n")
            }

            dbContextBuilder.append("\n--- PRICE OFFERS (${offers.size}) ---\n")
            offers.forEach { o ->
                dbContextBuilder.append("- Product ID: ${o.productId}, Supplier ID: ${o.supplierId}, Price: ${o.price} ${o.currency}, Origin: ${o.countryOfOrigin}, Manufacturer: ${o.manufacturer}, Supply Duration: ${o.supplyDurationDays} days, Qty: ${o.availableQty}\n")
            }

            dbContextBuilder.append("\nAnswer the user query accurately in Arabic or English based strictly on the above database records. If information is missing, state that clearly.")

            val systemPrompt = dbContextBuilder.toString()

            val baseUrl = provider.baseUrl.trimEnd('/')
            val endpoint = if (baseUrl.endsWith("/chat/completions")) baseUrl else "$baseUrl/chat/completions"

            val jsonBody = JSONObject().apply {
                put("model", provider.modelId)
                put("temperature", provider.temperature.toDouble())
                put("max_tokens", provider.maxTokens)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                })
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .post(requestBody)

            if (provider.apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${provider.apiKey}")
            }

            val response = client.newCall(requestBuilder.build()).execute()
            val responseBodyString = response.body?.string() ?: throw Exception("Empty response from AI server")

            if (!response.isSuccessful) {
                throw Exception("AI API Error (${response.code}): $responseBodyString")
            }

            val jsonResponse = JSONObject(responseBodyString)
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() > 0) {
                val message = choices.getJSONObject(0).getJSONObject("message")
                return@withContext message.getString("content")
            } else {
                return@withContext "No response choices returned from AI provider."
            }
        } catch (e: Exception) {
            // Fallback intelligent response based on local DB when API key is not configured or network fails
            return@withContext generateLocalSmartResponse(userPrompt, products, suppliers, offers, e.message)
        }
    }

    private fun generateLocalSmartResponse(
        query: String,
        products: List<ProductEntity>,
        suppliers: List<SupplierEntity>,
        offers: List<PriceOfferEntity>,
        errorMsg: String?
    ): String {
        val q = query.trim()
        val lowerQ = q.lowercase()

        // Match queries like "Ceftriaxone", "سيفترياكسون", "هندي", "الأسدين"
        val matchedProducts = products.filter {
            it.tradeNameEn.contains(q, true) ||
            it.tradeNameAr.contains(q, true) ||
            it.scientificNameEn.contains(q, true) ||
            it.scientificNameAr.contains(q, true) ||
            it.countryOfOrigin.contains(q, true) ||
            it.manufacturer.contains(q, true)
        }

        if (matchedProducts.isNotEmpty()) {
            val sb = StringBuilder("نتائج البحث الذكي في قاعدة بيانات ناهبال فارما (${matchedProducts.size} صنف مطابق):\n\n")
            matchedProducts.forEach { p ->
                val prodOffers = offers.filter { it.productId == p.id }
                sb.append("💊 *${p.tradeNameAr} (${p.tradeNameEn})*\n")
                sb.append("- الاسم العلمي: ${p.scientificNameEn}\n")
                sb.append("- التركيز والشكل: ${p.strength} - ${p.dosageForm} (${p.packSize})\n")
                sb.append("- المصنع والمنشأ: ${p.manufacturer} | المنشأ: ${p.countryOfOrigin}\n")
                if (prodOffers.isNotEmpty()) {
                    sb.append("- عروض الأسعار:\n")
                    prodOffers.forEach { o ->
                        val sup = suppliers.find { s -> s.id == o.supplierId }
                        sb.append("  • ${sup?.nameAr ?: "مورد"}: ${o.price} ${o.currency} (التوريد: ${o.supplyDurationDays} أيام)\n")
                    }
                } else {
                    sb.append("- عروض الأسعار: لا توجد عروض مسجلة حالياً.\n")
                }
                sb.append("\n")
            }
            return sb.toString()
        }

        return "ملاحظة: تعذر الاتصال بمزود الذكاء الاصطناعي الخارجي (${errorMsg ?: "API Key not set"}). لكن تم البحث محلياً في قاعدة بيانات ناهبال فارما ولم يتم العثور على مطابقة دقيقة لـ '$q'. يمكنك ضبط مفتاح API من صفحة إعدادات الذكاء الاصطناعي."
    }
}
