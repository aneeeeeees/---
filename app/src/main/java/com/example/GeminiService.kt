package com.example

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// --- Retrofit Request/Response models ---

data class GeminiPart(
    val text: String
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiGenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiContent? = null
)

data class GeminiCandidate(
    val content: GeminiContent?
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

// --- Interface for Gemini API and results ---
sealed class GeminiResult {
    data class Success(val topic: Topic) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    private fun cleanJson(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```json").removePrefix("```").trim()
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```").trim()
        }
        return text
    }

    /**
     * Call Gemini to generate a custom round.
     * Returns a GeminiResult object containing success Topic or detailed error message.
     */
    suspend fun generateCustomTopic(customPrompt: String? = null): GeminiResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext GeminiResult.Error(
                "مفتاح الـ API لـ Gemini غير مضاف. يرجى إدخال مفتاح الـ API الخاص بك في لوحة 'Secrets' في AI Studio لتفعيل التوليد بالذكاء الاصطناعي."
            )
        }

        val prompt = if (!customPrompt.isNullOrEmpty()) {
            "الموضوع المخصص: $customPrompt. " +
            "أنشئ كلمة سرية واحدة باللغة العربية تتعلق بهذا السير، و9 كلمات أخرى قريبة جداً ومربكة لحجب الكلمة والتمويه. " +
            "تأكد أن الكلمات التسع المتبقية تشترك مع الكلمة السرية في فئتها الدقيقة لتكون صعبة التخمين كلياً."
        } else {
            "اختر كلمة سرية عشوائية ممتعة وذكية باللغة العربية (أكلة، حيوان، رياضة، دولة، معلم سياحي، عملة، وظيفة، أو جماد مألوف). " +
            "ثم أنشئ 9 كلمات عربية أخرى قريبة جداً ومربكة تتداخل وتتشابه مع هذه الكلمة."
        }

        val finalPrompt = """
            $prompt
            
            يجب أن يكون الناتج بصيغة JSON تماماً ومطابقاً للشكل التالي فقط دون أي نصوص إضافية أو علامات ماركداون:
            {
              "word": "الكلمة السرية الأساسية هنا",
              "relatedWords": [
                "كلمة قريبة 1",
                "كلمة قريبة 2",
                "كلمة قريبة 3",
                "كلمة قريبة 4",
                "كلمة قريبة 5",
                "كلمة قريبة 6",
                "كلمة قريبة 7",
                "كلمة قريبة 8",
                "كلمة قريبة 9"
              ]
            }
            تأكد أن مصفوفة relatedWords تحتوي على 9 عناصر دقيقة وتتكامل مع الكلمة السرية.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = finalPrompt)))
            ),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.85f
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = "أنت مساعد متخصص في توليد محتوى ألعاب الكلمات العربية الجماعية الممتعة والمثيرة للضحك."))
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            val candidate = response.candidates?.firstOrNull()
            if (candidate == null) {
                return@withContext GeminiResult.Error("لم يُرجع خادم Gemini أي إجابة. يرجى المحاولة مرة أخرى.")
            }
            
            val jsonText = candidate.content?.parts?.firstOrNull()?.text
            if (jsonText.isNullOrEmpty()) {
                return@withContext GeminiResult.Error("إجابة الذكاء الاصطناعي فارغة.")
            }

            val cleanedText = cleanJson(jsonText)
                .replace("\"related_words\"", "\"relatedWords\"")

            val adapter = moshi.adapter(Topic::class.java)
            val topic = adapter.fromJson(cleanedText)
            if (topic == null || topic.word.isNullOrEmpty()) {
                return@withContext GeminiResult.Error("فشل في استخراج الكلمة السرية من الـ JSON المُولّد.")
            }
            if (topic.relatedWords.size < 9) {
                return@withContext GeminiResult.Error("أرجع الذكاء الاصطناعي عدد كلمات أقل من المطلوب (أرجع ${topic.relatedWords.size} فقط بدلاً من 9).")
            }
            
            GeminiResult.Success(topic)
        } catch (e: Exception) {
            e.printStackTrace()
            GeminiResult.Error(e.localizedMessage ?: "حدث خطأ غير معروف أثناء الاتصال بخوادم Gemini.")
        }
    }
}
