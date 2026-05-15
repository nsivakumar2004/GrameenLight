package com.grameenlight.app.utils

import java.util.Locale

/**
 * Generates unique, readable complaint IDs.
 * Format: GRL-XXXXXX (6 alphanumeric chars from timestamp + random salt)
 */
object ComplaintIdGenerator {

    fun generate(): String {
        val timestamp = System.currentTimeMillis().toString(36).uppercase(Locale.ROOT)
        val salt = (100..999).random().toString(36).uppercase(Locale.ROOT)
        return "GRL-${(timestamp + salt).takeLast(6)}"
    }
}
