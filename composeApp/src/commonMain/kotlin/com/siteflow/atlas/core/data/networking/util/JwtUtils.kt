package com.siteflow.atlas.core.data.networking.util

import com.siteflow.atlas.login.data.dto.UserRole
import kotlinx.serialization.json.*
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.text.get

object JwtUtils {

    @OptIn(ExperimentalEncodingApi::class)
    fun extractRole(token: String): UserRole {
        return try {
            val payload = token.split(".")[1]
            val padded  = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=')
            val json    = Json.parseToJsonElement(
                Base64.UrlSafe.decode(padded).decodeToString()
            ).jsonObject

            val roleStr = json["role"]?.jsonPrimitive?.content
            // Safe lookup — unknown roles (CMO, CFO, etc.) map to UNKNOWN
            UserRole.entries.firstOrNull { it.name == roleStr } ?: UserRole.UNKNOWN

        } catch (e: Exception) {
            UserRole.UNKNOWN
        }
    }

    /** Full display name from the JWT `name` claim, or null if unavailable. */
    @OptIn(ExperimentalEncodingApi::class)
    fun extractName(token: String): String? {
        return try {
            val payload = token.split(".")[1]
            val padded  = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=')
            val json    = Json.parseToJsonElement(
                Base64.UrlSafe.decode(padded).decodeToString()
            ).jsonObject
            json["name"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    /** Up-to-two-letter uppercase initials from a full name, e.g. "Riya Kapoor" → "RK". */
    fun initialsFromName(name: String?): String {
        if (name.isNullOrBlank()) return ""
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> ""
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
        }
    }
}
