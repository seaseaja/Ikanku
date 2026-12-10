package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hashes passwords kept in the local Room cache (used for offline login),
 * so the database never contains plaintext passwords.
 * PBKDF2WithHmacSHA1 is used because it is available from API 24 (minSdk).
 */
object PasswordHasher {
    private const val PREFIX = "pbkdf2"
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256

    fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return "$PREFIX$$ITERATIONS$${encode(salt)}$${encode(derive(password, salt, ITERATIONS))}"
    }

    /** True when [password] matches [stored]. Empty stored values never match. */
    fun verify(password: String, stored: String): Boolean {
        if (stored.isEmpty() || password.isEmpty()) return false
        val parts = stored.split("$")
        if (parts.size != 4 || parts[0] != PREFIX) {
            // Legacy row saved before hashing: compare in constant time; caller should re-hash.
            return MessageDigest.isEqual(password.toByteArray(), stored.toByteArray())
        }
        val iterations = parts[1].toIntOrNull() ?: return false
        val expected = decode(parts[3])
        return MessageDigest.isEqual(derive(password, decode(parts[2]), iterations), expected)
    }

    fun isHashed(stored: String): Boolean = stored.startsWith("$PREFIX$")

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(text: String): ByteArray = Base64.decode(text, Base64.NO_WRAP)
}
