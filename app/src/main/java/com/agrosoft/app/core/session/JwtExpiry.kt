package com.agrosoft.app.core.session

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

/** Lee la fecha de vencimiento (`exp`) de un JWT sin validar su firma. */
object JwtExpiry {

    /** Segundos desde 1970 en que vence el token, o null si no se puede leer. */
    fun expiresAtSeconds(token: String): Long? {
        val payload = token.split('.').getOrNull(1) ?: return null
        val json = runCatching { String(decodeBase64Url(payload), Charsets.UTF_8) }.getOrNull() ?: return null
        val exp = runCatching { (Json.parseToJsonElement(json) as? JsonObject)?.get("exp") }.getOrNull()
        return (exp as? JsonPrimitive)?.longOrNull
    }

    /** Un token que no se puede leer se considera vencido. */
    fun isExpired(token: String, nowMillis: Long): Boolean {
        val exp = expiresAtSeconds(token) ?: return true
        return exp * MILLIS_PER_SECOND <= nowMillis
    }

    private const val MILLIS_PER_SECOND = 1000L
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    // java.util.Base64 requiere API 26 y la app admite desde la 24.
    private fun decodeBase64Url(input: String): ByteArray {
        val bytes = ArrayList<Byte>()
        var buffer = 0
        var bits = 0
        for (char in input.trimEnd('=')) {
            val value = ALPHABET.indexOf(char)
            require(value >= 0) { "Carácter no válido en base64url" }
            buffer = (buffer shl BITS_PER_CHAR) or value
            bits += BITS_PER_CHAR
            if (bits >= BITS_PER_BYTE) {
                bits -= BITS_PER_BYTE
                bytes.add(((buffer shr bits) and BYTE_MASK).toByte())
            }
        }
        return bytes.toByteArray()
    }

    private const val BITS_PER_CHAR = 6
    private const val BITS_PER_BYTE = 8
    private const val BYTE_MASK = 0xFF
}
