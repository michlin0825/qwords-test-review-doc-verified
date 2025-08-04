package com.sample.qwords.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive unit tests for Word model class using AAA pattern.
 */
public class WordTest {

    private Word word;
    private final String testWord = "HELLO";

    @BeforeEach
    void setUp() {
        word = new Word(testWord);
    }

    @Test
    void testWordConstructor() {
        // Arrange
        String expectedWord = testWord;
        
        // Act
        Word actualWord = word;
        
        // Assert
        assertNotNull(actualWord, "Word instance should not be null");
        assertEquals(expectedWord, actualWord.getWord(), "Word should be initialized correctly");
    }

    @Test
    void testWordConstructorWithDifferentWords() {
        // Arrange
        String word1Text = "APPLE";
        String word2Text = "BRAVE";
        String word3Text = "CHAIR";
        
        // Act
        Word word1 = new Word(word1Text);
        Word word2 = new Word(word2Text);
        Word word3 = new Word(word3Text);
        
        // Assert
        assertEquals(word1Text, word1.getWord());
        assertEquals(word2Text, word2.getWord());
        assertEquals(word3Text, word3.getWord());
    }

    @Test
    void testWordConstructorWithEmptyString() {
        // Arrange
        String emptyString = "";
        
        // Act
        Word emptyWord = new Word(emptyString);
        
        // Assert
        assertEquals(emptyString, emptyWord.getWord());
    }

    @Test
    void testWordConstructorWithSingleCharacter() {
        // Arrange
        String singleChar = "A";
        
        // Act
        Word singleCharWord = new Word(singleChar);
        
        // Assert
        assertEquals(singleChar, singleCharWord.getWord());
    }

    @Test
    void testGetWord() {
        // Arrange
        String expectedWord = testWord;
        
        // Act
        String actualWord = word.getWord();
        
        // Assert
        assertEquals(expectedWord, actualWord, "getWord should return the correct word");
    }

    @Test
    void testContainsExistingCharacter() {
        // Arrange
        char charH = 'H';
        char charE = 'E';
        char charL = 'L';
        char charO = 'O';
        
        // Act
        boolean containsH = word.contains(charH);
        boolean containsE = word.contains(charE);
        boolean containsL = word.contains(charL);
        boolean containsO = word.contains(charO);
        
        // Assert
        assertTrue(containsH, "Word should contain 'H'");
        assertTrue(containsE, "Word should contain 'E'");
        assertTrue(containsL, "Word should contain 'L'");
        assertTrue(containsO, "Word should contain 'O'");
    }

    @Test
    void testContainsNonExistingCharacter() {
        // Arrange
        char charA = 'A';
        char charZ = 'Z';
        char charX = 'X';
        
        // Act
        boolean containsA = word.contains(charA);
        boolean containsZ = word.contains(charZ);
        boolean containsX = word.contains(charX);
        
        // Assert
        assertFalse(containsA, "Word should not contain 'A'");
        assertFalse(containsZ, "Word should not contain 'Z'");
        assertFalse(containsX, "Word should not contain 'X'");
    }

    @Test
    void testContainsCaseSensitive() {
        // Arrange
        String lowerCaseText = "hello";
        Word lowerCaseWord = new Word(lowerCaseText);
        char lowerH = 'h';
        char upperH = 'H';
        
        // Act
        boolean containsLowerH = lowerCaseWord.contains(lowerH);
        boolean containsUpperH = lowerCaseWord.contains(upperH);
        
        // Assert
        assertTrue(containsLowerH, "Should contain lowercase 'h'");
        assertFalse(containsUpperH, "Should not contain uppercase 'H'");
    }

    @Test
    void testContainsRepeatedCharacters() {
        // Arrange
        char charL = 'L';
        String repeatedWordText = "LETTER";
        Word repeatedWord = new Word(repeatedWordText);
        char charT = 'T';
        char charE = 'E';
        
        // Act
        boolean originalContainsL = word.contains(charL);
        boolean repeatedContainsT = repeatedWord.contains(charT);
        boolean repeatedContainsE = repeatedWord.contains(charE);
        
        // Assert
        assertTrue(originalContainsL, "Word should contain 'L' (appears twice)");
        assertTrue(repeatedContainsT, "Should contain 'T'");
        assertTrue(repeatedContainsE, "Should contain 'E'");
    }

    @Test
    void testIsCorrectWithMatchingGuess() {
        // Arrange
        char[] correctGuess = {'H', 'E', 'L', 'L', 'O'};
        
        // Act
        boolean isCorrect = word.isCorrect(correctGuess);
        
        // Assert
        assertTrue(isCorrect, "Should return true for correct guess");
    }

    @Test
    void testIsCorrectWithIncorrectGuess() {
        // Arrange
        char[] incorrectGuess = {'W', 'O', 'R', 'L', 'D'};
        
        // Act
        boolean isCorrect = word.isCorrect(incorrectGuess);
        
        // Assert
        assertFalse(isCorrect, "Should return false for incorrect guess");
    }

    @Test
    void testIsCorrectWithPartiallyCorrectGuess() {
        // Arrange
        char[] partialGuess = {'H', 'E', 'L', 'L', 'X'};
        
        // Act
        boolean isCorrect = word.isCorrect(partialGuess);
        
        // Assert
        assertFalse(isCorrect, "Should return false for partially correct guess");
    }

    @Test
    void testIsCorrectWithDifferentLength() {
        // Arrange
        char[] shortGuess = {'H', 'E', 'L'};
        char[] longGuess = {'H', 'E', 'L', 'L', 'O', 'W'};
        
        // Act
        boolean shortIsCorrect = word.isCorrect(shortGuess);
        boolean longIsCorrect = word.isCorrect(longGuess);
        
        // Assert
        assertFalse(shortIsCorrect, "Should return false for different length guess");
        assertFalse(longIsCorrect, "Should return false for longer guess");
    }

    @Test
    void testIsCorrectWithEmptyGuess() {
        // Arrange
        char[] emptyGuess = {};
        String emptyWordText = "";
        Word emptyWord = new Word(emptyWordText);
        
        // Act
        boolean emptyWordResult = emptyWord.isCorrect(emptyGuess);
        boolean nonEmptyWordResult = word.isCorrect(emptyGuess);
        
        // Assert
        assertTrue(emptyWordResult, "Empty word should match empty guess");
        assertFalse(nonEmptyWordResult, "Non-empty word should not match empty guess");
    }

    @Test
    void testGetInfoWithCorrectGuess() {
        // Arrange
        String correctGuess = "HELLO";
        String expectedResult = "+++++";
        
        // Act
        String actualResult = word.getInfo(correctGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "All characters should be correct position (+)");
    }

    @Test
    void testGetInfoWithIncorrectGuess() {
        // Arrange
        String incorrectGuess = "WORLD";
        String expectedResult = "X?X+X"; // W-X, O-?, R-X, L-+, D-X
        
        // Act
        String actualResult = word.getInfo(incorrectGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should show correct feedback for each position");
    }

    @Test
    void testGetInfoWithMixedGuess() {
        // Arrange
        String mixedGuess = "LEMON";
        String expectedResult = "?+X?X"; // L-?, E-+, M-X, O-?, N-X
        
        // Act
        String actualResult = word.getInfo(mixedGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should show mixed feedback");
    }

    @Test
    void testGetInfoWithRepeatedCharacters() {
        // Arrange
        String testWordText = "APPLE";
        Word testWord = new Word(testWordText);
        String guess = "PLEAS";
        String expectedResult = "????X"; // P-?, L-?, E-?, A-?, S-X
        
        // Act
        String actualResult = testWord.getInfo(guess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should handle repeated characters correctly");
    }

    @Test
    void testGetInfoWithAllWrongCharacters() {
        // Arrange
        String wrongGuess = "WORLD";
        
        // Act
        String result = word.getInfo(wrongGuess);
        
        // Assert
        assertTrue(result.contains("X"), "Should contain wrong character markers");
        assertTrue(result.contains("+"), "Should contain correct position marker for L");
    }

    @Test
    void testGetInfoWithSameLength() {
        // Arrange
        String guess = "HELPS";
        int expectedLength = 5;
        
        // Act
        String result = word.getInfo(guess);
        
        // Assert
        assertEquals(expectedLength, result.length(), "Result should have same length as word");
    }

    @Test
    void testGetInfoCaseSensitive() {
        // Arrange
        String lowerCaseGuess = "hello";
        String expectedResult = "XXXXX"; // All lowercase should not match uppercase
        
        // Act
        String actualResult = word.getInfo(lowerCaseGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Case sensitive comparison should show all wrong");
    }

    @Test
    void testGetInfoWithConsoleOutput() {
        // Arrange
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        String guess = "HELLO";
        
        try {
            // Act
            word.getInfo(guess);
            String output = outputStream.toString();
            
            // Assert
            assertTrue(output.contains("Word: " + testWord), "Should print the word");
            assertTrue(output.contains("Guess: HELLO"), "Should print the guess");
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void testGetInfoWithDifferentLengths() {
        // Arrange
        String shortWordText = "CAT";
        Word shortWord = new Word(shortWordText);
        String longerGuess = "CATCH";
        String shorterGuess = "CA";
        
        // Act
        String result1 = shortWord.getInfo(longerGuess);
        String result2 = shortWord.getInfo(shorterGuess);
        
        // Assert
        assertEquals("+++", result1.substring(0, 3), "Should handle first 3 characters correctly");
        assertEquals("++", result2, "Should handle shorter guess");
    }

    @Test
    void testGetInfoWithComplexRepeatedCharacters() {
        // Arrange
        String wordText = "LETTER";
        Word testWord = new Word(wordText);
        String guess = "TELLER";
        String expectedResult = "?+?X++"; // Complex repeated character logic
        
        // Act
        String actualResult = testWord.getInfo(guess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should handle complex repeated characters correctly");
    }

    @Test
    void testGetInfoWithAllSameCharacter() {
        // Arrange
        String sameCharWordText = "AAA";
        Word sameCharWord = new Word(sameCharWordText);
        String matchingGuess = "AAA";
        String nonMatchingGuess = "BBB";
        String expectedMatch = "+++";
        String expectedNoMatch = "XXX";
        
        // Act
        String matchResult = sameCharWord.getInfo(matchingGuess);
        String noMatchResult = sameCharWord.getInfo(nonMatchingGuess);
        
        // Assert
        assertEquals(expectedMatch, matchResult, "All same characters should be all correct");
        assertEquals(expectedNoMatch, noMatchResult, "No matching characters should be all wrong");
    }

    @Test
    void testGetInfoEdgeCasesWithArrayBounds() {
        // Arrange
        String singleCharText = "A";
        Word singleCharWord = new Word(singleCharText);
        String matchingGuess = "A";
        String nonMatchingGuess = "B";
        String expectedMatch = "+";
        String expectedNoMatch = "X";
        
        // Act
        String matchResult = singleCharWord.getInfo(matchingGuess);
        String noMatchResult = singleCharWord.getInfo(nonMatchingGuess);
        
        // Assert
        assertEquals(expectedMatch, matchResult, "Single character exact match");
        assertEquals(expectedNoMatch, noMatchResult, "Single character no match");
    }

    @Test
    void testWordImmutability() {
        // Arrange
        String originalWord = word.getWord();
        String testGuess = "WORLD";
        
        // Act
        word.getInfo(testGuess); // This should not change the word
        String wordAfterOperation = word.getWord();
        
        // Assert
        assertEquals(originalWord, wordAfterOperation, "Word should remain unchanged");
    }

    @Test
    void testMultipleGetInfoCalls() {
        // Arrange
        String guess = "HELLO";
        
        // Act
        String result1 = word.getInfo(guess);
        String result2 = word.getInfo(guess);
        
        // Assert
        assertEquals(result1, result2, "Multiple calls with same input should return same result");
    }

    @Test
    void testGetInfoWithSpecialCharacters() {
        // Arrange
        String specialWordText = "A-B";
        Word specialWord = new Word(specialWordText);
        String specialGuess = "A-B";
        String expectedResult = "+++";
        
        // Act
        String actualResult = specialWord.getInfo(specialGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should handle special characters correctly");
    }

    @Test
    void testGetInfoWithNumbers() {
        // Arrange
        String numberWordText = "123";
        Word numberWord = new Word(numberWordText);
        String numberGuess = "123";
        String expectedResult = "+++";
        
        // Act
        String actualResult = numberWord.getInfo(numberGuess);
        
        // Assert
        assertEquals(expectedResult, actualResult, "Should handle numbers correctly");
    }

    @Test
    void testWordWithSpaces() {
        // Arrange
        String spaceWordText = "A B";
        Word spaceWord = new Word(spaceWordText);
        char spaceChar = ' ';
        String spaceGuess = "A B";
        String expectedResult = "+++";
        
        // Act
        boolean containsSpace = spaceWord.contains(spaceChar);
        String guessResult = spaceWord.getInfo(spaceGuess);
        
        // Assert
        assertTrue(containsSpace, "Should contain space character");
        assertEquals(expectedResult, guessResult, "Should handle spaces correctly");
    }
}
