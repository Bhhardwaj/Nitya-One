package com.nityaone.app.ai.service

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.nityaone.app.ai.config.AiConfig
import com.nityaone.app.ai.registry.NityaToolRegistry
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull

data class AiServiceResponse(
    val replyText: String,
    val functionCalls: List<AiFunctionCall> = emptyList(),
    val promptTokens: Int = 0,
    val candidateTokens: Int = 0,
    val totalTokens: Int = 0
)

data class AiFunctionCall(
    val name: String,
    val args: Map<String, Any?>,
    val callId: String? = null
)

interface NityaAiService {
    suspend fun generateResponse(
        prompt: String,
        systemInstruction: Content,
        history: List<Content>,
        tools: List<Tool>
    ): AiServiceResponse

    suspend fun continueWithToolResult(
        historyWithCalls: List<Content>,
        toolName: String,
        toolResultData: Map<String, Any?>,
        systemInstruction: Content,
        tools: List<Tool>
    ): AiServiceResponse
}

/**
 * Production AI service using the official Firebase AI Logic SDK with the
 * Gemini Developer API backend (GenerativeBackend.googleAI()) and default model.
 */
class FirebaseNityaAiService(
    private val modelName: String = AiConfig.DEFAULT_MODEL
) : NityaAiService {

    override suspend fun generateResponse(
        prompt: String,
        systemInstruction: Content,
        history: List<Content>,
        tools: List<Tool>
    ): AiServiceResponse {
        val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            tools = tools
        )

        val fullContents = history + content(role = "user") { text(prompt) }
        val response = generativeModel.generateContent(fullContents)

        val functionCalls = response.functionCalls.map { fc ->
            AiFunctionCall(
                name = fc.name,
                args = fc.args.mapValues { it.value.toAny() },
                callId = fc.id
            )
        }

        val usage = response.usageMetadata
        return AiServiceResponse(
            replyText = response.text ?: "",
            functionCalls = functionCalls,
            promptTokens = usage?.promptTokenCount ?: 0,
            candidateTokens = usage?.candidatesTokenCount ?: 0,
            totalTokens = usage?.totalTokenCount ?: 0
        )
    }

    override suspend fun continueWithToolResult(
        historyWithCalls: List<Content>,
        toolName: String,
        toolResultData: Map<String, Any?>,
        systemInstruction: Content,
        tools: List<Tool>
    ): AiServiceResponse {
        val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            tools = tools
        )

        val jsonResult = toolResultData.toJsonObject()
        val toolResponseContent = content(role = "user") {
            part(FunctionResponsePart(toolName, jsonResult))
        }

        val fullContents = historyWithCalls + toolResponseContent
        val response = generativeModel.generateContent(fullContents)

        val functionCalls = response.functionCalls.map { fc ->
            AiFunctionCall(
                name = fc.name,
                args = fc.args.mapValues { it.value.toAny() },
                callId = fc.id
            )
        }

        val usage = response.usageMetadata
        return AiServiceResponse(
            replyText = response.text ?: "",
            functionCalls = functionCalls,
            promptTokens = usage?.promptTokenCount ?: 0,
            candidateTokens = usage?.candidatesTokenCount ?: 0,
            totalTokens = usage?.totalTokenCount ?: 0
        )
    }
}

/**
 * Deterministic test implementation for JVM unit tests and offline testing.
 * Strictly avoids external network calls.
 */
class FakeNityaAiService : NityaAiService {
    var fixedResponse: AiServiceResponse? = null
    var nextFunctionCall: AiFunctionCall? = null

    override suspend fun generateResponse(
        prompt: String,
        systemInstruction: Content,
        history: List<Content>,
        tools: List<Tool>
    ): AiServiceResponse {
        val custom = fixedResponse
        if (custom != null) return custom

        val fc = nextFunctionCall
        if (fc != null) {
            return AiServiceResponse(
                replyText = "",
                functionCalls = listOf(fc),
                promptTokens = 15,
                candidateTokens = 10,
                totalTokens = 25
            )
        }

        // Deterministic heuristics for common test queries
        val lower = prompt.lowercase()
        return when {
            lower.contains("water") || lower.contains("paani") -> {
                AiServiceResponse(
                    replyText = "",
                    functionCalls = listOf(
                        AiFunctionCall("log_water", mapOf("amountMl" to 250))
                    )
                )
            }
            lower.contains("meeting") || lower.contains("ca meeting") -> {
                AiServiceResponse(
                    replyText = "",
                    functionCalls = listOf(
                        AiFunctionCall(
                            "create_meeting",
                            mapOf(
                                "title" to "CA Meeting",
                                "date" to "2026-09-22",
                                "startTime" to "11:00"
                            )
                        )
                    )
                )
            }
            lower.contains("roti") || lower.contains("egg") -> {
                AiServiceResponse(
                    replyText = "",
                    functionCalls = listOf(
                        AiFunctionCall(
                            "log_meal",
                            mapOf(
                                "mealType" to "BREAKFAST",
                                "foods" to listOf(
                                    mapOf("foodName" to "Roti (Whole Wheat)", "quantity" to 2.0),
                                    mapOf("foodName" to "Whole Egg (Boiled)", "quantity" to 3.0),
                                    mapOf("foodName" to "Banana", "quantity" to 1.0)
                                )
                            )
                        )
                    )
                )
            }
            lower.contains("push day") || lower.contains("workout") -> {
                AiServiceResponse(
                    replyText = "",
                    functionCalls = listOf(
                        AiFunctionCall(
                            "start_workout",
                            mapOf("templateName" to "Push Day")
                        )
                    )
                )
            }
            else -> {
                AiServiceResponse(
                    replyText = "Hello! I am Nitya, your lifestyle companion. How can I assist you today?",
                    functionCalls = emptyList()
                )
            }
        }
    }

    override suspend fun continueWithToolResult(
        historyWithCalls: List<Content>,
        toolName: String,
        toolResultData: Map<String, Any?>,
        systemInstruction: Content,
        tools: List<Tool>
    ): AiServiceResponse {
        val summary = toolResultData["summary"]?.toString() ?: "Action executed."
        return AiServiceResponse(
            replyText = "I've handled that for you: $summary",
            functionCalls = emptyList()
        )
    }
}

// Helpers for JsonElement conversion
internal fun JsonElement.toAny(): Any? = when (this) {
    is JsonPrimitive -> {
        if (this.isString) this.content
        else this.booleanOrNull ?: this.longOrNull ?: this.doubleOrNull ?: this.content
    }
    is JsonArray -> this.map { it.toAny() }
    is JsonObject -> this.mapValues { it.value.toAny() }
    is JsonNull -> null
}

internal fun Map<String, Any?>.toJsonObject(): JsonObject {
    val map = this.mapValues { (_, value) -> value.toJsonElement() }
    return JsonObject(map)
}

internal fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is String -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    is Map<*, *> -> {
        val subMap = mutableMapOf<String, JsonElement>()
        for ((k, v) in this) {
            if (k != null) subMap[k.toString()] = v.toJsonElement()
        }
        JsonObject(subMap)
    }
    is Collection<*> -> JsonArray(this.map { it.toJsonElement() })
    else -> JsonPrimitive(this.toString())
}
