package com.nityaone.app.ai.config

/**
 * Centralized configuration for AI and Gemini models in Nitya One.
 * Strictly adheres to Phase 6 requirements: single centralized model definition,
 * cost-efficient 'gemini-3.5-flash-lite', and strict security rules.
 */
object AiConfig {
    const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
    const val MAX_HISTORY_MESSAGES = 10
    const val MAX_TOOL_CALL_ROUNDS = 5
}
