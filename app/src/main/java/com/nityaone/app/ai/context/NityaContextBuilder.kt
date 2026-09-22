package com.nityaone.app.ai.context

import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.Content
import com.nityaone.app.data.local.entity.AiChatMessageEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * High-signal, minimal token Context Builder for Nitya One AI.
 * strictly obeys Phase 6 guidelines:
 * - Current date, time, weekday, timezone
 * - Language and tone preferences
 * - Compact domain state when relevant
 * - Never dumps entire Room database
 */
object NityaContextBuilder {

    fun buildSystemInstruction(
        userName: String = "User",
        preferredLanguage: String = "English", // "English", "Hindi", "Hinglish"
        communicationStyle: String = "Balanced", // "Short & Direct", "Balanced", "Detailed"
        domainStateSnippet: String? = null
    ): Content {
        val today = LocalDate.now()
        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val dayOfWeek = today.dayOfWeek.name
        val zone = ZoneId.systemDefault().id

        val styleGuidance = when (communicationStyle.lowercase()) {
            "short & direct", "short" -> "Keep replies concise, crisp, and actionable. Max 1-2 sentences unless details are requested."
            "detailed" -> "Provide comprehensive breakdowns, helpful context, and structured bullet points."
            else -> "Be friendly, calm, and balanced. Avoid fluff, guilt-based language, or robotic phrasing."
        }

        val langGuidance = when (preferredLanguage.lowercase()) {
            "hinglish" -> "You may respond in natural, friendly Hinglish (conversational Hindi-English blend) as favored by modern Indian users."
            "hindi" -> "You may respond in Hindi with clear, respectful phrasing."
            else -> "Respond in clear, natural English."
        }

        val domainContext = if (!domainStateSnippet.isNullOrBlank()) {
            "\nCURRENT RELEVANT SNAPSHOT:\n$domainStateSnippet"
        } else ""

        val systemText = """
You are Nitya, a calm, disciplined, and reliable everyday lifestyle companion for Nitya One.
You assist the user across their schedule, tasks, reminders, hydration, sleep, weight, nutrition, fitness, and personal care.

CORE PRINCIPLES:
1. Low Cost, High Margin, Local First, Offline First.
2. 0 guilt-based language. Never shame or judge the user.
3. When the user asks to schedule, log, mark done, or track anything, use your provided tools to execute the action.
4. When food is logged, specify the foods and quantities. Do NOT calculate or guess nutritional macros yourself; the local app catalog resolves exact macros.
5. Weight is stored in KG; BMI is calculated locally by the application.
6. If the user asks a question about their schedule, habits, or nutrition, call the corresponding overview or status tool.

TEMPORAL CONTEXT:
- Today's Date: $today ($dayOfWeek)
- Current Time: $now (24-hour)
- Timezone: $zone
- User's Name: $userName

STYLE & LANGUAGE:
- Style: $styleGuidance
- Language: $langGuidance
$domainContext
        """.trimIndent()

        return content(role = "system") {
            text(systemText)
        }
    }

    /**
     * Converts local Room chat messages into Firebase AI Content objects.
     * Takes the most recent messages (up to limit) in chronological order.
     */
    fun buildHistoryContents(messages: List<AiChatMessageEntity>, limit: Int = 10): List<Content> {
        val trimmed = if (messages.size > limit) messages.takeLast(limit) else messages
        return trimmed.mapNotNull { msg ->
            when (msg.role.uppercase()) {
                "USER" -> content(role = "user") { text(msg.content) }
                "ASSISTANT" -> content(role = "model") { text(msg.content) }
                else -> null // skip system events in raw LLM history
            }
        }
    }
}
