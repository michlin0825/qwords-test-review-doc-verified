package com.sample.qwords.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Secure utility class for cryptographic operations with enhanced security.
 * 
 * This class provides secure cryptographic utilities using modern algorithms,
 * proper IV management, and secure key handling practices.
 */
public class RandomUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(RandomUtils.class);
    
    // Enhanced AES-GCM configuration
    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final String KEY_ALGORITHM = "AES";
    private static final int GCM_IV_LENGTH = 12; // 96 bits recommended for GCM
    private static final int GCM_TAG_LENGTH = 16; // 128 bits authentication tag
    private static final int AES_KEY_LENGTH = 256; // 256-bit AES key
    
    // Secure random number generator
    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * Creates a secure AES-GCM cipher instance with proper IV management.
     * 
     * @return CipherResult containing configured cipher and IV
     * @throws SecurityException if cipher initialization fails
     */
    public static CipherResult createSecureCipher() {
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            
            // Generate secure random IV for GCM
            byte[] iv = generateSecureIV();
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
            
            logger.debug("Successfully initialized {} cipher with secure IV", CIPHER_ALGORITHM);
            return new CipherResult(cipher, iv, gcmSpec);
            
        } catch (NoSuchAlgorithmException e) {
            logger.error("Cryptographic algorithm not available: {}", CIPHER_ALGORITHM, e);
            throw new SecurityException("Required cryptographic algorithm not available", e);
        } catch (NoSuchPaddingException e) {
            logger.error("Padding scheme not available for cipher: {}", CIPHER_ALGORITHM, e);
            throw new SecurityException("Required padding scheme not available", e);
        }
    }

    /**
     * Generates a secure AES key for encryption operations.
     * 
     * @return SecretKey for AES encryption
     * @throws SecurityException if key generation fails
     */
    public static SecretKey generateSecureKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(KEY_ALGORITHM);
            keyGenerator.init(AES_KEY_LENGTH, secureRandom);
            SecretKey key = keyGenerator.generateKey();
            
            logger.debug("Generated secure {}-bit AES key", AES_KEY_LENGTH);
            return key;
            
        } catch (NoSuchAlgorithmException e) {
            logger.error("Key generation algorithm not available: {}", KEY_ALGORITHM, e);
            throw new SecurityException("Key generation failed", e);
        }
    }

    /**
     * Creates a SecretKey from byte array with validation.
     * 
     * @param keyBytes the key bytes (must be 32 bytes for AES-256)
     * @return SecretKey instance
     * @throws SecurityException if key is invalid
     */
    public static SecretKey createKeyFromBytes(byte[] keyBytes) {
        if (keyBytes == null || keyBytes.length != (AES_KEY_LENGTH / 8)) {
            throw new SecurityException("Invalid key length. Expected " + (AES_KEY_LENGTH / 8) + " bytes");
        }
        
        return new SecretKeySpec(keyBytes, KEY_ALGORITHM);
    }

    /**
     * Generates a secure random IV for GCM mode.
     * 
     * @return secure random IV bytes
     */
    public static byte[] generateSecureIV() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        secureRandom.nextBytes(iv);
        return iv;
    }
    
    /**
     * Generates a secure random number within the specified range.
     * 
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return secure random integer
     * @throws IllegalArgumentException if min >= max
     */
    public static int getSecureRandomInt(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("Min value must be less than max value");
        }
        
        return secureRandom.nextInt(max - min) + min;
    }
    
    /**
     * Generates secure random bytes.
     * 
     * @param length number of bytes to generate
     * @return array of secure random bytes
     * @throws IllegalArgumentException if length is negative
     */
    public static byte[] getSecureRandomBytes(int length) {
        if (length < 0) {
            throw new IllegalArgumentException("Length cannot be negative");
        }
        
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);
        return bytes;
    }

    /**
     * Securely wipes sensitive data from memory.
     * 
     * @param sensitiveData array to wipe
     */
    public static void secureClear(byte[] sensitiveData) {
        if (sensitiveData != null) {
            java.util.Arrays.fill(sensitiveData, (byte) 0);
        }
    }

    /**
     * Result class containing cipher configuration and IV.
     */
    public static class CipherResult {
        private final Cipher cipher;
        private final byte[] iv;
        private final GCMParameterSpec gcmSpec;

        public CipherResult(Cipher cipher, byte[] iv, GCMParameterSpec gcmSpec) {
            this.cipher = cipher;
            this.iv = iv.clone(); // Defensive copy
            this.gcmSpec = gcmSpec;
        }

        public Cipher getCipher() {
            return cipher;
        }

        public byte[] getIV() {
            return iv.clone(); // Defensive copy
        }

        public GCMParameterSpec getGCMSpec() {
            return gcmSpec;
        }
    }
}
