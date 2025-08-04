package com.sample.qwords.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for RandomUtils utility methods using AAA pattern.
 * Tests enhanced cryptographic functionality with proper IV management.
 */
public class RandomUtilsTest {

    /**
     * Test that createSecureCipher() returns a valid cipher with IV
     */
    @Test
    public void testCreateSecureCipherReturnsValidResult() {
        // Arrange & Act
        RandomUtils.CipherResult result = RandomUtils.createSecureCipher();
        
        // Assert
        assertNotNull(result, "CipherResult should not be null");
        assertNotNull(result.getCipher(), "Cipher should not be null");
        assertNotNull(result.getIV(), "IV should not be null");
        assertNotNull(result.getGCMSpec(), "GCM spec should not be null");
        assertEquals("AES/GCM/NoPadding", result.getCipher().getAlgorithm(), "Cipher algorithm should be AES/GCM/NoPadding");
        assertEquals(12, result.getIV().length, "IV should be 12 bytes for GCM");
    }

    /**
     * Test that generateSecureKey() creates a valid AES key
     */
    @Test
    public void testGenerateSecureKeyReturnsValidKey() {
        // Arrange & Act
        SecretKey key = RandomUtils.generateSecureKey();
        
        // Assert
        assertNotNull(key, "Secret key should not be null");
        assertEquals("AES", key.getAlgorithm(), "Key algorithm should be AES");
        assertEquals(32, key.getEncoded().length, "Key should be 256 bits (32 bytes)");
    }

    /**
     * Test that createKeyFromBytes() validates key length
     */
    @Test
    public void testCreateKeyFromBytesValidatesLength() {
        // Arrange
        byte[] validKey = new byte[32]; // 256 bits
        byte[] invalidKey = new byte[16]; // 128 bits - invalid for our config
        
        // Act & Assert
        assertDoesNotThrow(() -> {
            SecretKey key = RandomUtils.createKeyFromBytes(validKey);
            assertNotNull(key, "Should create key from valid bytes");
        });
        
        assertThrows(SecurityException.class, () -> {
            RandomUtils.createKeyFromBytes(invalidKey);
        }, "Should throw exception for invalid key length");
    }

    /**
     * Test that generateSecureIV() returns correct length IV
     */
    @Test
    public void testGenerateSecureIVReturnsCorrectLength() {
        // Arrange & Act
        byte[] iv = RandomUtils.generateSecureIV();
        
        // Assert
        assertNotNull(iv, "IV should not be null");
        assertEquals(12, iv.length, "IV should be 12 bytes for GCM");
    }

    /**
     * Test that generateSecureIV() returns different values
     */
    @Test
    public void testGenerateSecureIVReturnsDifferentValues() {
        // Arrange & Act
        byte[] iv1 = RandomUtils.generateSecureIV();
        byte[] iv2 = RandomUtils.generateSecureIV();
        
        // Assert
        assertNotNull(iv1, "First IV should not be null");
        assertNotNull(iv2, "Second IV should not be null");
        assertFalse(java.util.Arrays.equals(iv1, iv2), 
                   "Two IVs should be different");
    }

    /**
     * Test that getSecureRandomInt() generates numbers within the specified range
     */
    @Test
    public void testGetSecureRandomIntWithinRange() {
        // Arrange
        int min = 1;
        int max = 10;
        
        // Act
        int randomInt = RandomUtils.getSecureRandomInt(min, max);
        
        // Assert
        assertTrue(randomInt >= min, "Random int should be >= min");
        assertTrue(randomInt < max, "Random int should be < max");
    }

    /**
     * Test that getSecureRandomInt() throws exception for invalid range
     */
    @Test
    public void testGetSecureRandomIntThrowsExceptionForInvalidRange() {
        // Arrange
        int min = 10;
        int max = 5; // Invalid: min >= max
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            RandomUtils.getSecureRandomInt(min, max);
        }, "Should throw IllegalArgumentException for invalid range");
    }

    /**
     * Test that getSecureRandomBytes() returns correct number of bytes
     */
    @Test
    public void testGetSecureRandomBytesReturnsCorrectLength() {
        // Arrange
        int length = 16;
        
        // Act
        byte[] randomBytes = RandomUtils.getSecureRandomBytes(length);
        
        // Assert
        assertNotNull(randomBytes, "Random bytes should not be null");
        assertEquals(length, randomBytes.length, "Should return correct number of bytes");
    }

    /**
     * Test that getSecureRandomBytes() throws exception for negative length
     */
    @Test
    public void testGetSecureRandomBytesThrowsExceptionForNegativeLength() {
        // Arrange
        int negativeLength = -1;
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            RandomUtils.getSecureRandomBytes(negativeLength);
        }, "Should throw IllegalArgumentException for negative length");
    }

    /**
     * Test that secureClear() properly wipes sensitive data
     */
    @Test
    public void testSecureClearWipesSensitiveData() {
        // Arrange
        byte[] sensitiveData = {1, 2, 3, 4, 5};
        byte[] originalData = sensitiveData.clone();
        
        // Act
        RandomUtils.secureClear(sensitiveData);
        
        // Assert
        assertFalse(java.util.Arrays.equals(originalData, sensitiveData), 
                   "Data should be wiped after secureClear");
        for (byte b : sensitiveData) {
            assertEquals(0, b, "All bytes should be zero after wipe");
        }
    }

    /**
     * Test that secureClear() handles null input gracefully
     */
    @Test
    public void testSecureClearHandlesNullInput() {
        // Arrange & Act & Assert
        assertDoesNotThrow(() -> {
            RandomUtils.secureClear(null);
        }, "Should handle null input without throwing exception");
    }

    /**
     * Test that CipherResult provides defensive copies of IV
     */
    @Test
    public void testCipherResultProvidesDefensiveCopies() {
        // Arrange
        RandomUtils.CipherResult result = RandomUtils.createSecureCipher();
        
        // Act
        byte[] iv1 = result.getIV();
        byte[] iv2 = result.getIV();
        iv1[0] = (byte) 0xFF; // Modify first copy
        
        // Assert
        assertNotSame(iv1, iv2, "Should return different instances");
        assertNotEquals(iv1[0], iv2[0], "Modifying one copy should not affect another");
    }
}
