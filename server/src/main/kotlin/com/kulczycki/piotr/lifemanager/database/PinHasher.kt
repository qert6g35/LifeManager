package com.kulczycki.piotr.lifemanager.database

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PinHasher {
    private const val iterations = 120_000
    private const val keyLength = 256
    private const val saltLength = 16
    private val random = SecureRandom()

    fun hash(pin: String): String {
        val salt = ByteArray(saltLength)
        random.nextBytes(salt)
        return encode(salt, derive(pin, salt))
    }

    fun matches(pin: String, encoded: String): Boolean {
        val parts = encoded.split("$")
        if (parts.size != 2) return false
        val salt = Base64.getDecoder().decode(parts[0])
        val expected = Base64.getDecoder().decode(parts[1])
        return MessageDigest.isEqual(expected, derive(pin, salt))
    }

    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, keyLength)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
    }

    private fun encode(salt: ByteArray, hash: ByteArray) =
        "${Base64.getEncoder().encodeToString(salt)}$${Base64.getEncoder().encodeToString(hash)}"
}
