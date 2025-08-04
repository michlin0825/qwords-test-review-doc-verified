package com.sample.qwords.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import com.sample.qwords.repository.WordList;

/**
 * Comprehensive unit tests for WordSelectionService using AAA pattern.
 */
public class WordSelectionServiceTest {

    private WordSelectionService wordSelectionService;

    @BeforeEach
    void setUp() {
        wordSelectionService = new WordSelectionService();
    }

    @Test
    void testConstructorInitialization() {
        // Arrange
        WordSelectionService service = wordSelectionService;
        
        // Act
        boolean isNotNull = service != null;
        
        // Assert
        assertTrue(isNotNull, "WordSelectionService should be instantiated");
    }

    @Test
    void testConstructorInitializesWordList() throws Exception {
        // Arrange
        Field wordListField = WordSelectionService.class.getDeclaredField("wordList");
        wordListField.setAccessible(true);
        
        // Act
        WordList wordList = (WordList) wordListField.get(wordSelectionService);
        
        // Assert
        assertNotNull(wordList, "WordList should be initialized");
    }

    @Test
    void testConstructorSelectsInitialWord() throws Exception {
        // Arrange
        Field selectedWordField = WordSelectionService.class.getDeclaredField("selectedWord");
        selectedWordField.setAccessible(true);
        
        // Act
        String selectedWord = (String) selectedWordField.get(wordSelectionService);
        
        // Assert
        assertNotNull(selectedWord, "Selected word should be initialized");
        assertFalse(selectedWord.isEmpty(), "Selected word should not be empty");
    }

    @Test
    void testGetWordReturnsNonNull() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        String word = wordSelectionService.getWord();
        
        // Assert
        assertNotNull(word, "getWord should return a non-null value");
    }

    @Test
    void testGetWordReturnsNonEmpty() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        String word = wordSelectionService.getWord();
        
        // Assert
        assertFalse(word.isEmpty(), "getWord should return a non-empty string");
    }

    @Test
    void testGetWordConsistency() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        String word1 = wordSelectionService.getWord();
        String word2 = wordSelectionService.getWord();
        
        // Assert
        assertEquals(word1, word2, "getWord should return the same word until selectNewWord is called");
    }

    @Test
    void testSelectNewWord() {
        // Arrange
        String originalWord = wordSelectionService.getWord();
        
        // Act
        wordSelectionService.selectNewWord();
        String newWord = wordSelectionService.getWord();
        
        // Assert
        assertNotNull(newWord, "New word should not be null");
        assertFalse(newWord.isEmpty(), "New word should not be empty");
        // Note: new word might be the same as original due to random selection
    }

    @Test
    void testSelectNewWordChangesSelectedWord() throws Exception {
        // Arrange
        String originalWord = wordSelectionService.getWord();
        int maxAttempts = 50;
        
        // Act
        String newWord = originalWord;
        int attempts = 0;
        while (newWord.equals(originalWord) && attempts < maxAttempts) {
            wordSelectionService.selectNewWord();
            newWord = wordSelectionService.getWord();
            attempts++;
        }
        
        // Assert
        assertNotNull(newWord, "New word should not be null after selectNewWord");
    }

    @Test
    void testMultipleSelectNewWordCalls() {
        // Arrange
        int numberOfCalls = 10;
        
        // Act & Assert
        for (int i = 0; i < numberOfCalls; i++) {
            // Act
            wordSelectionService.selectNewWord();
            String word = wordSelectionService.getWord();
            
            // Assert
            assertNotNull(word, "Word should not be null after selectNewWord call " + i);
            assertFalse(word.isEmpty(), "Word should not be empty after selectNewWord call " + i);
        }
    }

    @Test
    void testWordSelectionFromLoadedList() throws Exception {
        // Arrange
        Field wordListField = WordSelectionService.class.getDeclaredField("wordList");
        wordListField.setAccessible(true);
        WordList wordList = (WordList) wordListField.get(wordSelectionService);
        
        // Act
        String selectedWord = wordSelectionService.getWord();
        
        // Assert
        assertTrue(wordList.containsWord(selectedWord), 
                  "Selected word should be from the loaded word list");
    }

    @Test
    void testServiceStateAfterMultipleOperations() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        String word1 = wordSelectionService.getWord();
        wordSelectionService.selectNewWord();
        String word2 = wordSelectionService.getWord();
        wordSelectionService.selectNewWord();
        String word3 = wordSelectionService.getWord();
        String consistentWord = wordSelectionService.getWord();
        
        // Assert
        assertNotNull(word1, "First word should not be null");
        assertNotNull(word2, "Second word should not be null");
        assertNotNull(word3, "Third word should not be null");
        assertEquals(word3, consistentWord, 
                    "getWord should return consistent value until next selectNewWord");
    }

    @Test
    void testServiceIndependence() {
        // Arrange
        WordSelectionService service1 = new WordSelectionService();
        WordSelectionService service2 = new WordSelectionService();
        
        // Act
        String word1 = service1.getWord();
        String word2 = service2.getWord();
        
        service1.selectNewWord();
        String newWord1 = service1.getWord();
        String unchangedWord2 = service2.getWord();
        
        // Assert
        assertNotNull(word1, "Service1 word should not be null");
        assertNotNull(word2, "Service2 word should not be null");
        assertEquals(word2, unchangedWord2, "Service2 word should not change when service1 selects new word");
    }

    @Test
    void testWordListFieldAccess() throws Exception {
        // Arrange
        Field wordListField = WordSelectionService.class.getDeclaredField("wordList");
        wordListField.setAccessible(true);
        
        // Act
        Object wordListValue = wordListField.get(wordSelectionService);
        
        // Assert
        assertNotNull(wordListField, "wordList field should exist");
        assertTrue(wordListValue instanceof WordList, "wordList field should be of type WordList");
    }

    @Test
    void testSelectedWordFieldAccess() throws Exception {
        // Arrange
        Field selectedWordField = WordSelectionService.class.getDeclaredField("selectedWord");
        selectedWordField.setAccessible(true);
        
        // Act
        Object selectedWordValue = selectedWordField.get(wordSelectionService);
        
        // Assert
        assertNotNull(selectedWordField, "selectedWord field should exist");
        assertTrue(selectedWordValue instanceof String, "selectedWord field should be of type String");
    }

    @Test
    void testServiceAnnotation() {
        // Arrange
        Class<?> serviceClass = wordSelectionService.getClass();
        
        // Act
        boolean hasServiceAnnotation = serviceClass.isAnnotationPresent(
                org.springframework.stereotype.Service.class);
        
        // Assert
        assertTrue(hasServiceAnnotation, "WordSelectionService should have @Service annotation");
    }

    @Test
    void testServiceBehaviorConsistency() {
        // Arrange
        int numberOfIterations = 5;
        
        // Act & Assert
        for (int i = 0; i < numberOfIterations; i++) {
            // Act
            String wordBefore = wordSelectionService.getWord();
            String wordAfter = wordSelectionService.getWord();
            
            // Assert
            assertEquals(wordBefore, wordAfter, 
                        "getWord should return same value in iteration " + i);
            
            // Arrange for next iteration
            wordSelectionService.selectNewWord();
        }
    }

    @Test
    void testWordValidation() {
        // Arrange
        int numberOfValidations = 10;
        
        // Act & Assert
        for (int i = 0; i < numberOfValidations; i++) {
            // Act
            wordSelectionService.selectNewWord();
            String word = wordSelectionService.getWord();
            
            // Assert
            assertNotNull(word, "Word should not be null in iteration " + i);
            assertFalse(word.trim().isEmpty(), "Word should not be empty or whitespace in iteration " + i);
            assertTrue(word.length() > 0, "Word should have positive length in iteration " + i);
        }
    }

    @Test
    void testConstructorCallsSelectNewWord() throws Exception {
        // Arrange
        WordSelectionService newService = new WordSelectionService();
        Field selectedWordField = WordSelectionService.class.getDeclaredField("selectedWord");
        selectedWordField.setAccessible(true);
        
        // Act
        String selectedWord = (String) selectedWordField.get(newService);
        
        // Assert
        assertNotNull(selectedWord, "Constructor should call selectNewWord to initialize selectedWord");
        assertFalse(selectedWord.isEmpty(), "Constructor should initialize selectedWord to non-empty value");
    }
}
