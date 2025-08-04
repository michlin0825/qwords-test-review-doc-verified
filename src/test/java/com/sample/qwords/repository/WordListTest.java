package com.sample.qwords.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive tests for WordList class using AAA pattern.
 */
public class WordListTest {

    private WordList wordList;

    @BeforeEach
    void setUp() {
        wordList = new WordList();
        // Clear the default loaded words for most tests
        wordList.clearWordList();
    }

    @Test
    void testDefaultConstructorLoadsWords() {
        // Arrange
        // (No specific arrangement needed)
        
        // Act
        WordList defaultWordList = new WordList();
        List<String> wordListContent = defaultWordList.getWordList();
        
        // Assert
        assertNotNull(wordListContent);
        assertFalse(wordListContent.isEmpty(), "Default word list should not be empty");
    }

    @Test
    void testAddWord() {
        // Arrange
        String testWord = "testword";
        
        // Act
        wordList.addWord(testWord);
        
        // Assert
        assertTrue(wordList.containsWord(testWord), "Word should be added to the list");
    }

    @Test
    void testAddDuplicateWord() {
        // Arrange
        String testWord = "duplicate";
        wordList.addWord(testWord);
        int initialSize = wordList.getWordList().size();
        
        // Act
        wordList.addWord(testWord); // Add same word again
        int finalSize = wordList.getWordList().size();
        
        // Assert
        assertEquals(initialSize, finalSize, "Duplicate words should not be added");
    }

    @Test
    void testAddNullWord() {
        // Arrange
        int initialSize = wordList.getWordList().size();
        String nullWord = null;
        
        // Act
        wordList.addWord(nullWord);
        int finalSize = wordList.getWordList().size();
        
        // Assert
        assertEquals(initialSize, finalSize, "Null words should not be added");
    }

    @Test
    void testContainsWord() {
        // Arrange
        String testWord = "contains";
        String nonExistentWord = "nonexistent";
        wordList.addWord(testWord);
        
        // Act
        boolean containsExisting = wordList.containsWord(testWord);
        boolean containsNonExistent = wordList.containsWord(nonExistentWord);
        
        // Assert
        assertTrue(containsExisting, "Should find existing word");
        assertFalse(containsNonExistent, "Should not find non-existing word");
    }

    @Test
    void testContainsNullWord() {
        // Arrange
        String nullWord = null;
        
        // Act
        boolean containsNull = wordList.containsWord(nullWord);
        
        // Assert
        assertFalse(containsNull, "Should return false for null word");
    }

    @Test
    void testRemoveWord() {
        // Arrange
        String testWord = "remove";
        wordList.addWord(testWord);
        
        // Act
        boolean removeResult = wordList.removeWord(testWord);
        boolean stillContains = wordList.containsWord(testWord);
        
        // Assert
        assertTrue(removeResult, "Should successfully remove existing word");
        assertFalse(stillContains, "Word should no longer exist after removal");
    }

    @Test
    void testRemoveNonExistentWord() {
        // Arrange
        String nonExistentWord = "nonexistent";
        
        // Act
        boolean removeResult = wordList.removeWord(nonExistentWord);
        
        // Assert
        assertFalse(removeResult, "Should return false when removing non-existent word");
    }

    @Test
    void testClearWordList() {
        // Arrange
        wordList.addWord("word1");
        wordList.addWord("word2");
        
        // Act
        wordList.clearWordList();
        
        // Assert
        assertTrue(wordList.getWordList().isEmpty(), "Word list should be empty after clearing");
    }

    @Test
    void testGetRandomWord() {
        // Arrange
        wordList.addWord("apple");
        wordList.addWord("banana");
        wordList.addWord("cherry");
        
        // Act
        String randomWord = wordList.getRandomWord();
        
        // Assert
        assertNotNull(randomWord, "Random word should not be null");
        assertTrue(wordList.containsWord(randomWord), "Random word should exist in the list");
    }

    @Test
    void testGetRandomWordFromEmptyList() {
        // Arrange
        // wordList is already cleared in setUp()
        
        // Act
        String randomWord = wordList.getRandomWord();
        
        // Assert
        assertNull(randomWord, "Random word from empty list should be null");
    }

    @Test
    void testGetWordsByLength() {
        // Arrange
        wordList.addWord("cat");
        wordList.addWord("dog");
        wordList.addWord("elephant");
        wordList.addWord("bird");
        int threeLetterLength = 3;
        int eightLetterLength = 8;
        
        // Act
        List<String> threeLetterWords = wordList.getWordsByLength(threeLetterLength);
        List<String> eightLetterWords = wordList.getWordsByLength(eightLetterLength);
        
        // Assert
        assertEquals(2, threeLetterWords.size(), "Should find 2 three-letter words");
        assertTrue(threeLetterWords.contains("cat"));
        assertTrue(threeLetterWords.contains("dog"));
        assertEquals(1, eightLetterWords.size(), "Should find 1 eight-letter word");
        assertTrue(eightLetterWords.contains("elephant"));
    }

    @Test
    void testShuffleWordList() {
        // Arrange
        List<String> originalWords = Arrays.asList("apple", "banana", "cherry", "date", "elderberry");
        for (String word : originalWords) {
            wordList.addWord(word);
        }
        List<String> beforeShuffle = new ArrayList<>(wordList.getWordList());
        
        // Act
        wordList.shuffleWordList();
        List<String> afterShuffle = wordList.getWordList();
        
        // Assert
        assertEquals(beforeShuffle.size(), afterShuffle.size(), "Size should remain the same after shuffle");
        assertTrue(afterShuffle.containsAll(beforeShuffle), "All original words should still be present");
    }

    @Test
    void testGetWordAtIndex() {
        // Arrange
        wordList.addWord("first");
        wordList.addWord("second");
        List<String> words = wordList.getWordList();
        
        // Act
        String firstWord = words.get(0);
        String secondWord = words.get(1);
        
        // Assert
        assertEquals("first", firstWord, "Should get correct word at index 0");
        assertEquals("second", secondWord, "Should get correct word at index 1");
    }

    @Test
    void testGetWordAtInvalidIndex() {
        // Arrange
        wordList.addWord("only");
        int invalidIndex = 5;
        
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> {
            wordList.getWordAtIndex(invalidIndex);
        }, "Should throw exception for invalid index");
    }

    @Test
    void testSaveAndLoadWordListFromFile(@TempDir Path tempDir) throws IOException, WordList.WordListException {
        // Arrange
        Path tempFile = tempDir.resolve("test-words.txt");
        wordList.addWord("save");
        wordList.addWord("load");
        wordList.addWord("test");
        
        // Act
        wordList.saveWordListToFile(tempFile.toString());
        
        WordList newWordList = new WordList();
        newWordList.clearWordList(); // Clear default words
        newWordList.loadWordListFromFile(tempFile.toString());
        
        // Assert
        assertEquals(3, newWordList.getWordList().size(), "Loaded word list should have 3 words");
        assertTrue(newWordList.containsWord("save"));
        assertTrue(newWordList.containsWord("load"));
        assertTrue(newWordList.containsWord("test"));
    }

    @Test
    void testConstructorWithFilePath(@TempDir Path tempDir) throws IOException, WordList.WordListException {
        // Arrange
        Path tempFile = tempDir.resolve("constructor-test.txt");
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            writer.write("constructor\n");
            writer.write("test\n");
            writer.write("words\n");
        }
        
        // Act
        WordList fileWordList = new WordList(tempFile.toString());
        
        // Assert
        assertEquals(3, fileWordList.getWordList().size(), "Should load 3 words from file");
        assertTrue(fileWordList.containsWord("constructor"));
        assertTrue(fileWordList.containsWord("test"));
        assertTrue(fileWordList.containsWord("words"));
    }

    @Test
    void testGetLastWord() {
        // Arrange
        wordList.addWord("first");
        wordList.addWord("second");
        
        // Act
        wordList.getRandomWord(); // Get a random word to set currentWord
        wordList.getRandomWord(); // Get another random word to set lastWord
        String lastWord = wordList.getLastWord();
        
        // Assert
        if (lastWord != null) {
            assertTrue(wordList.containsWord(lastWord), "Last word should exist in the word list");
        }
    }

    @Test
    void testGetWords() {
        // Arrange
        wordList.addWord("get");
        wordList.addWord("words");
        wordList.addWord("method");
        int expectedSize = 3;
        
        // Act
        List<String> words = wordList.getWords();
        int originalSize = wordList.getWordList().size();
        
        // Assert
        assertEquals(expectedSize, words.size(), "Should return all words");
        assertTrue(words.contains("get"));
        assertTrue(words.contains("words"));
        assertTrue(words.contains("method"));
        
        // Test that modifying returned list doesn't affect original
        words.clear();
        assertEquals(originalSize, wordList.getWordList().size(), "Original list should not be affected");
    }

    @Test
    void testDefaultWordsAreLoaded() {
        // Arrange
        WordList freshWordList = new WordList();
        
        // Act
        List<String> defaultWords = freshWordList.getWordList();
        String randomWord = freshWordList.getRandomWord();
        
        // Assert
        assertFalse(defaultWords.isEmpty(), "Default word list should contain words");
        assertTrue(defaultWords.size() > 0, "Should have loaded words from classpath");
        assertNotNull(randomWord, "Should be able to get a random word from default list");
        assertTrue(defaultWords.contains(randomWord), "Random word should be from the default list");
    }

    @Test
    void testGetWordAtIndexMethod() {
        // Arrange
        WordList wordList = new WordList();
        int firstIndex = 0;
        int secondIndex = 1;
        
        // Act
        String word = wordList.getWordAtIndex(firstIndex);
        
        // Assert
        assertNotNull(word, "Word at index 0 should not be null");
        assertTrue(word.length() > 0, "Word should not be empty");
        
        if (wordList.getWords().size() > 1) {
            // Act
            String word2 = wordList.getWordAtIndex(secondIndex);
            
            // Assert
            assertNotNull(word2, "Word at index 1 should not be null");
        }
    }

    @Test
    void testResetInstance() {
        // Arrange
        WordList wordList = new WordList();
        
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> {
            wordList.resetInstance();
        }, "resetInstance should throw UnsupportedOperationException");
    }

    @Test
    void testLoadWordsFromFileErrorHandling() {
        // Arrange
        String nonExistentFile = "non-existent-file.txt";
        
        // Act & Assert
        assertThrows(FileNotFoundException.class, () -> {
            new WordList(nonExistentFile);
        }, "Should throw FileNotFoundException for non-existent file");
    }

    @Test
    void testLoadWordsFromFileWithIOException() throws IOException {
        // Arrange
        File tempFile = File.createTempFile("test-words", ".txt");
        tempFile.deleteOnExit();
        
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test1\ntest2\ntest3\n");
        }
        
        String filePath = tempFile.getAbsolutePath();
        tempFile.delete(); // Delete to cause FileNotFoundException
        
        // Act & Assert
        assertThrows(FileNotFoundException.class, () -> {
            new WordList(filePath);
        }, "Should throw FileNotFoundException for deleted file");
    }

    @Test
    void testLoadWordsFromFileWithEmptyLines() throws IOException, WordList.WordListException {
        // Arrange
        File tempFile = File.createTempFile("test-empty-lines", ".txt");
        tempFile.deleteOnExit();
        
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("apple\n\n  \nbanana\n   cherry   \n\n");
        }
        
        // Act
        WordList wordList = new WordList(tempFile.getAbsolutePath());
        List<String> words = wordList.getWords();
        long emptyCount = words.stream().filter(String::isEmpty).count();
        
        // Assert
        assertTrue(words.contains("apple"), "Should contain apple");
        assertTrue(words.contains("banana"), "Should contain banana");
        assertTrue(words.contains("cherry"), "Should contain cherry");
        assertFalse(words.contains(""), "Implementation should skip empty lines");
        assertEquals(0, emptyCount, "Should have 0 empty strings as empty lines are skipped");
    }
}
