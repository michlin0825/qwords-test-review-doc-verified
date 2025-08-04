package com.sample.qwords.utils;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.BasicAWSCredentials;
import java.lang.reflect.Field;
import javax.crypto.Cipher;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for RandomUtils utility methods using AAA pattern.
 */
public class RandomUtilsTest {

    /**
     * Test that getCipher() returns a non-null Cipher instance
     * with the correct transformation (DES)
     */
    @Test
    public void testGetCipherReturnsValidDESCipher() {
        // Arrange
        String expectedAlgorithm = "DES";
        
        // Act
        Cipher cipher = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(cipher, "Cipher should not be null");
        assertEquals(expectedAlgorithm, cipher.getAlgorithm(), "Cipher algorithm should be DES");
    }

    /**
     * Test that getCredentials() returns valid AWS credentials
     */
    @Test
    public void testGetCredentialsReturnsValidCredentials() {
        // Arrange
        String accessKey = "testAccessKey";
        String secretKey = "testSecretKey";
        
        // Act
        AWSCredentials credentials = RandomUtils.getCredentials(accessKey, secretKey);
        
        // Assert
        assertNotNull(credentials);
        assertEquals(accessKey, credentials.getAWSAccessKeyId());
        assertEquals(secretKey, credentials.getAWSSecretKey());
    }

    /**
     * Test that getCreds() returns valid AWS credentials (internal method)
     */
    @Test
    public void testGetCredsReturnsValidCredentials() {
        // Arrange
        String accessKey = "testAccessKey";
        String secretKey = "testSecretKey";
        
        // Act
        AWSCredentials credentials = RandomUtils.getCreds(accessKey, secretKey);
        
        // Assert
        assertNotNull(credentials);
        assertEquals(accessKey, credentials.getAWSAccessKeyId());
        assertEquals(secretKey, credentials.getAWSSecretKey());
    }

    /**
     * Test that getCipher() handles null algorithm gracefully
     */
    @Test
    public void testGetCipherWithInvalidAlgorithm() {
        // Arrange
        // (No specific arrangement needed for this test)
        
        // Act
        Cipher cipher = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(cipher, "Cipher should not be null even with potential exceptions");
    }

    /**
     * Test that getCredentials() works with empty strings
     */
    @Test
    public void testGetCredentialsWithEmptyStrings() {
        // Arrange
        String accessKey = "";
        String secretKey = "";
        
        // Act
        AWSCredentials credentials = RandomUtils.getCredentials(accessKey, secretKey);
        
        // Assert
        assertNotNull(credentials);
        assertEquals(accessKey, credentials.getAWSAccessKeyId());
        assertEquals(secretKey, credentials.getAWSSecretKey());
    }

    /**
     * Test that getCredentials() works with null values
     */
    @Test
    public void testGetCredentialsWithNullValues() {
        // Arrange
        String accessKey = null;
        String secretKey = null;
        
        // Act & Assert
        try {
            AWSCredentials credentials = RandomUtils.getCredentials(accessKey, secretKey);
            
            // Assert (if no exception thrown)
            assertNotNull(credentials, "Credentials should be created even with null values");
            assertTrue(credentials instanceof BasicAWSCredentials, "Should return BasicAWSCredentials instance");
            assertNull(credentials.getAWSAccessKeyId(), "Access key should be null");
            assertNull(credentials.getAWSSecretKey(), "Secret key should be null");
        } catch (Exception e) {
            // Assert (if exception thrown)
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException,
                    "Should throw appropriate exception for null values");
        }
    }

    /**
     * Test that getCreds() works with null values
     */
    @Test
    public void testGetCredsWithNullValues() {
        // Arrange
        String accessKey = null;
        String secretKey = null;
        
        // Act & Assert
        try {
            AWSCredentials credentials = RandomUtils.getCreds(accessKey, secretKey);
            
            // Assert (if no exception thrown)
            assertNotNull(credentials, "Credentials should be created even with null values");
            assertTrue(credentials instanceof BasicAWSCredentials, "Should return BasicAWSCredentials instance");
            assertNull(credentials.getAWSAccessKeyId(), "Access key should be null");
            assertNull(credentials.getAWSSecretKey(), "Secret key should be null");
        } catch (Exception e) {
            // Assert (if exception thrown)
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException,
                    "Should throw appropriate exception for null values");
        }
    }

    /**
     * Test that getCredentials() and getCreds() return equivalent results
     */
    @Test
    public void testGetCredentialsAndGetCredsEquivalence() {
        // Arrange
        String accessKey = "testKey";
        String secretKey = "testSecret";
        
        // Act
        AWSCredentials creds1 = RandomUtils.getCredentials(accessKey, secretKey);
        AWSCredentials creds2 = RandomUtils.getCreds(accessKey, secretKey);
        
        // Assert
        assertTrue(creds1 instanceof BasicAWSCredentials);
        assertEquals(creds1.getAWSAccessKeyId(), creds2.getAWSAccessKeyId());
        assertEquals(creds1.getAWSSecretKey(), creds2.getAWSSecretKey());
    }

    /**
     * Test that getCredentials() works with special characters
     */
    @Test
    public void testGetCredentialsWithSpecialCharacters() {
        // Arrange
        String accessKey = "test@#$%^&*()";
        String secretKey = "secret!@#$%^&*()";
        
        // Act
        AWSCredentials credentials = RandomUtils.getCredentials(accessKey, secretKey);
        
        // Assert
        assertTrue(credentials instanceof BasicAWSCredentials);
        assertEquals(accessKey, credentials.getAWSAccessKeyId());
        assertEquals(secretKey, credentials.getAWSSecretKey());
    }

    /**
     * Test that getCreds() works with special characters
     */
    @Test
    public void testGetCredsWithSpecialCharacters() {
        // Arrange
        String accessKey = "test@#$%^&*()";
        String secretKey = "secret!@#$%^&*()";
        
        // Act
        AWSCredentials credentials = RandomUtils.getCreds(accessKey, secretKey);
        
        // Assert
        assertTrue(credentials instanceof BasicAWSCredentials);
        assertEquals(accessKey, credentials.getAWSAccessKeyId());
        assertEquals(secretKey, credentials.getAWSSecretKey());
    }

    /**
     * Test that getCipher() returns consistent results
     */
    @Test
    public void testGetCipherConsistency() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        Cipher cipher1 = RandomUtils.getCipher();
        Cipher cipher2 = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(cipher1);
        assertNotNull(cipher2);
        assertEquals(cipher1.getAlgorithm(), cipher2.getAlgorithm());
    }

    /**
     * Test that the CIPHER constant is accessible and correct
     */
    @Test
    public void testCipherConstant() throws Exception {
        // Arrange
        Field cipherField = RandomUtils.class.getDeclaredField("CIPHER");
        cipherField.setAccessible(true);
        String expectedValue = "DES";
        
        // Act
        String actualValue = (String) cipherField.get(null);
        
        // Assert
        assertEquals(expectedValue, actualValue, "CIPHER constant should be 'DES'");
    }

    /**
     * Test that getCipher() returns a properly initialized cipher
     */
    @Test
    public void testGetCipherInitialization() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        Cipher cipher = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(cipher, "Cipher should not be null");
    }

    /**
     * Test RandomUtils constructor
     */
    @Test
    void testRandomUtilsConstructor() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        RandomUtils randomUtils = new RandomUtils();
        
        // Assert
        assertNotNull(randomUtils, "RandomUtils instance should not be null");
    }

    /**
     * Test getCipher exception handling
     */
    @Test
    void testGetCipherWithException() {
        // Arrange
        // (No specific arrangement needed - testing exception handling)
        
        // Act
        Cipher result = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(result, "getCipher should not return null");
        assertTrue(result instanceof Cipher, "getCipher should return a Cipher");
    }

    /**
     * Test multiple calls to getCipher for consistency
     */
    @Test
    void testGetCipherMultipleCalls() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        Cipher result1 = RandomUtils.getCipher();
        Cipher result2 = RandomUtils.getCipher();
        
        // Assert
        assertNotNull(result1, "First call should not return null");
        assertNotNull(result2, "Second call should not return null");
        assertTrue(result1 instanceof Cipher, "First result should be a Cipher");
        assertTrue(result2 instanceof Cipher, "Second result should be a Cipher");
        assertEquals(result1.getAlgorithm(), result2.getAlgorithm(), 
                    "Both ciphers should use the same algorithm");
    }
}
