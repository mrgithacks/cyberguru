package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object GeminiRepository {
    private const val API_KEY = BuildConfig.GEMINI_API_KEY

    suspend fun getChefResponse(prompt: String, systemPrompt: String? = null): String {
        // Safe check for empty API key
        if (API_KEY.isEmpty() || API_KEY == "MY_GEMINI_API_KEY" || API_KEY.startsWith("MY_")) {
            return generateMockResponse(prompt, systemPrompt)
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemPrompt?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = RetrofitClient.service.generateContent(API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No signal matching transmission constraints. Try again, Nomad."
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback gracefully to Mock Agent if there is a connection issue
            generateMockResponse(prompt, systemPrompt)
        }
    }

    private fun generateMockResponse(prompt: String, systemPrompt: String?): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("malware") || lowercase.contains("virus") || lowercase.contains("trojan") -> {
                "🤖 **[MALWARE AI SECURITY CO-PILOT]** analyzed your snippet.\n\n" +
                "- **Analysis**: The snippet pattern demonstrates payload execution hooks or classic system API interactions.\n" +
                "- **Behavior Indicator**: Suspicious shell process spawning via command strings.\n" +
                "- **Mitigation**: Sandbox the execution, apply strict container policies, and filter process tree hierarchy signals."
            }
            lowercase.contains("linux") || lowercase.contains("terminal") || lowercase.contains("bash") -> {
                "🐧 **[LINUX BASH CHANCELLOR AI]** online.\n\n" +
                "- **System Help**: To query active open network listening ports with detailed PID ownership, execute state command `ss -tulnp` or `netstat -plntu` with root status.\n" +
                "- **Insight**: Ensure your `/etc/hosts` and local DNS rules are shielded from arbitrary hijacking scripts."
            }
            lowercase.contains("network") || lowercase.contains("ping") || lowercase.contains("port") || lowercase.contains("packet") -> {
                "🌐 **[NETWORKING AI SPECIALIST]** active.\n\n" +
                "- **Packet Insight**: Observed networking protocol header configurations. Ensure MTU sizing resides at 1500 bytes to prevent packet fragmentation.\n" +
                "- **Command**: Execute `traceroute` or `traceroute6` to inspect hops across dynamic gateway paths."
            }
            lowercase.contains("sql") || lowercase.contains("injected") || lowercase.contains("injection") -> {
                "🛡️ **[WEB SECURITY SHIELD]** active.\n\n" +
                "- **SQLi Mechanics**: Query bypass exploits such as `' OR '1'='1` evaluate to ALWAYS TRUE, tricking data validation loops.\n" +
                "- **Correction**: Rely strictly on **Prepared Statements** and bound input parameters. Blacklisting inputs is vulnerable to evasion encodings."
            }
            lowercase.contains("xss") || lowercase.contains("cross-site") -> {
                "💻 **[WEB SEC ARCHITECT AI]** active.\n\n" +
                "- **XSS Vector**: Unescaped user inputs echoing in HTML tag scopes execute context-level Javascript instructions.\n" +
                "- **Fix**: Apply standard Context-Aware HTML escaping or run with a strict Content Security Policy (CSP) header configuration."
            }
            else -> {
                "🤖 **[CYBER GURU AI SYSTEM]** online.\n\n" +
                "Welcome back, Pentester! This is a secure operational node. I am equipped to assist you across ethical learning paradigms:\n\n" +
                "1. **Lab Sandboxes** (Linux Shell, SQLi, XSS, Password Cracking simulation)\n" +
                "2. **Threat Intelligence Feeds** (Latest critical global CVEs)\n" +
                "3. **ATS Resume Optimization** and career mock interview practice\n\n" +
                "Ask me anything about networking flags, digital forensics trace tactics, malware telemetry analysis, or Linux commands!"
            }
        }
    }
}
