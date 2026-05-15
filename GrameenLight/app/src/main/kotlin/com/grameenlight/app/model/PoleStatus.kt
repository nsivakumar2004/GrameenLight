package com.grameenlight.app.model

/**
 * Represents the current status of a lamp post (pole).
 */
enum class PoleStatus(val displayName: String, val emoji: String) {
    WORKING("Working", "💡"),
    FUSED("Fused / Dead", "🔴"),
    BURNING_DAY("Burning in Day", "⚠️")
}
