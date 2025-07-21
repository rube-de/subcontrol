package com.subscriptionmanager.domain.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.crypto.SecretKeyFactory
import java.util.Base64

/**
 * SecurityManager handles encryption and decryption operations for backup data
 * Uses AES-256-GCM encryption with PBKDF2 key derivation
 */
class SecurityManager {
    
    companion object {
        private const val ALGORITHM = "AES"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val KEY_LENGTH = 256
        private const val IV_LENGTH = 12 // 96 bits for GCM
        private const val TAG_LENGTH = 128 // 128 bits for GCM tag
        private const val SALT_LENGTH = 32
        private const val PBKDF2_ITERATIONS = 100000
    }
    
    /**
     * Encrypts backup data with a user-provided password
     * 
     * @param data The data to encrypt
     * @param password The user-provided password
     * @return Base64-encoded encrypted data with salt and IV
     */
    fun encryptBackupData(data: String, password: String): String {
        try {
            // Generate random salt and IV
            val salt = generateRandomBytes(SALT_LENGTH)
            val iv = generateRandomBytes(IV_LENGTH)
            
            // Derive key from password using PBKDF2
            val key = deriveKeyFromPassword(password, salt)
            
            // Encrypt the data
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val keySpec = SecretKeySpec(key, ALGORITHM)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH, iv)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec)
            
            val encryptedData = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
            
            // Combine salt + IV + encrypted data
            val combined = salt + iv + encryptedData
            
            return Base64.getEncoder().encodeToString(combined)
        } catch (e: Exception) {
            throw SecurityException("Failed to encrypt backup data", e)
        }
    }
    
    /**
     * Decrypts backup data with a user-provided password
     * 
     * @param encryptedData Base64-encoded encrypted data with salt and IV
     * @param password The user-provided password
     * @return Decrypted data as string
     */
    fun decryptBackupData(encryptedData: String, password: String): String {
        try {
            // Decode from Base64
            val combined = Base64.getDecoder().decode(encryptedData)
            
            // Extract salt, IV, and encrypted data
            val salt = combined.sliceArray(0 until SALT_LENGTH)
            val iv = combined.sliceArray(SALT_LENGTH until SALT_LENGTH + IV_LENGTH)
            val encrypted = combined.sliceArray(SALT_LENGTH + IV_LENGTH until combined.size)
            
            // Derive key from password using the same salt
            val key = deriveKeyFromPassword(password, salt)
            
            // Decrypt the data
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val keySpec = SecretKeySpec(key, ALGORITHM)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec)
            
            val decryptedData = cipher.doFinal(encrypted)
            
            return String(decryptedData, Charsets.UTF_8)
        } catch (e: Exception) {
            throw SecurityException("Failed to decrypt backup data - invalid password or corrupted data", e)
        }
    }
    
    /**
     * Derives an encryption key from a password using PBKDF2
     * 
     * @param password The password to derive from
     * @param salt The salt for key derivation
     * @return The derived key bytes
     */
    private fun deriveKeyFromPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
        val key = factory.generateSecret(spec)
        spec.clearPassword()
        return key.encoded
    }
    
    /**
     * Generates cryptographically secure random bytes
     * 
     * @param length The number of bytes to generate
     * @return Random byte array
     */
    private fun generateRandomBytes(length: Int): ByteArray {
        val bytes = ByteArray(length)
        SecureRandom().nextBytes(bytes)
        return bytes
    }
    
    /**
     * Validates if the provided data appears to be valid encrypted backup data
     * 
     * @param encryptedData The data to validate
     * @return true if the data appears valid, false otherwise
     */
    fun isValidEncryptedData(encryptedData: String): Boolean {
        return try {
            val decoded = Base64.getDecoder().decode(encryptedData)
            // Check minimum length (salt + IV + some encrypted data)
            decoded.size >= SALT_LENGTH + IV_LENGTH + 16
        } catch (e: Exception) {
            false
        }
    }
}