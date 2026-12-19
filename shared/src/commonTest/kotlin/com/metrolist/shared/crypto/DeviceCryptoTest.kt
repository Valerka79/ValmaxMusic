/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DeviceCryptoTest {
    @Test
    fun ecdhSharedSecretMatches() {
        if (!cryptoAvailable) return
        val a = DeviceCrypto.generateEcKeyPair()
        val b = DeviceCrypto.generateEcKeyPair()
        val sa = DeviceCrypto.deriveSharedSecret(a.privateKeyPkcs8, b.publicKeyUncompressed)
        val sb = DeviceCrypto.deriveSharedSecret(b.privateKeyPkcs8, a.publicKeyUncompressed)
        assertContentEquals(sa, sb)
        assertTrue(sa.isNotEmpty())
    }

    @Test
    fun hkdfMatchesRfc5869TestVector() {
        val output =
            DeviceCrypto.hkdfSha256(
                ikm = "0b".repeat(22).hexToBytes(),
                salt = "000102030405060708090a0b0c".hexToBytes(),
                info = "f0f1f2f3f4f5f6f7f8f9".hexToBytes(),
            )

        assertContentEquals(
            "3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf".hexToBytes(),
            output,
        )
    }

    @Test
    fun aesGcmRoundTrip() {
        if (!cryptoAvailable) return
        val key = DeviceCrypto.hkdfSha256("k".encodeToByteArray(), null, "i".encodeToByteArray())
        val plain = "secret payload".encodeToByteArray()
        val aad = "PING:1".encodeToByteArray()
        val ct = DeviceCrypto.aesGcmEncrypt(key, plain, aad)
        assertTrue(ct.size > plain.size)
        val back = DeviceCrypto.aesGcmDecrypt(key, ct, aad)
        assertContentEquals(plain, back)
    }

    @Test
    fun aesGcmFailsWithWrongKey() {
        if (!cryptoAvailable) return
        val key1 = DeviceCrypto.hkdfSha256("a".encodeToByteArray(), null, "i".encodeToByteArray())
        val key2 = DeviceCrypto.hkdfSha256("b".encodeToByteArray(), null, "i".encodeToByteArray())
        val aad = "PING:1".encodeToByteArray()
        val ct = DeviceCrypto.aesGcmEncrypt(key1, "x".encodeToByteArray(), aad)
        var threw = false
        try {
            DeviceCrypto.aesGcmDecrypt(key2, ct, aad)
        } catch (_: Exception) {
            threw = true
        }
        assertTrue(threw)
    }

    @Test
    fun aesGcmRejectsChangedEnvelopeMetadata() {
        if (!cryptoAvailable) return
        val key = DeviceCrypto.hkdfSha256("k".encodeToByteArray(), null, "i".encodeToByteArray())
        val ciphertext =
            DeviceCrypto.aesGcmEncrypt(
                key,
                "payload".encodeToByteArray(),
                "PING:1".encodeToByteArray(),
            )

        assertFailsWith<Exception> {
            DeviceCrypto.aesGcmDecrypt(key, ciphertext, "PONG:1".encodeToByteArray())
        }
        assertFailsWith<Exception> {
            DeviceCrypto.aesGcmDecrypt(key, ciphertext, "PING:2".encodeToByteArray())
        }
    }

    @Test
    fun base64RoundTripsAndRejectsMalformedInput() {
        assertEquals("", ByteArray(0).toBase64())
        assertContentEquals(byteArrayOf(), "".fromBase64())
        assertEquals("aGVsbG8=", "hello".encodeToByteArray().toBase64())
        assertContentEquals("hello".encodeToByteArray(), "aGVsbG8=".fromBase64())
        assertFailsWith<IllegalArgumentException> { "aGV!sbG8=".fromBase64() }
        assertFailsWith<IllegalArgumentException> { "a===".fromBase64() }
        assertFailsWith<IllegalArgumentException> { "aGVsbG8".fromBase64() }
        assertFailsWith<IllegalArgumentException> { "Zh==".fromBase64() }
    }
}

private fun String.hexToBytes(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
