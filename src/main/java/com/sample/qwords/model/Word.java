package com.sample.qwords.model;

import java.util.Arrays;

/**
 * Represents a word in the word guessing game.
 * This class provides functionality to check guesses against the target word
 * and provides feedback in the form of position and character matching information.
 */
public class Word {
    private String word;
    private char[] characters;

    /**
     * Constructs a new Word instance with the specified word.
     * 
     * @param word the target word for the game
     */
    public Word(String word) {
        this.word = word;
        this.characters = word.toCharArray();
    }

    /**
     * Gets the word string.
     * 
     * @return the word as a string
     */
    public String getWord() {
        return word;
    }

    /**
     * Checks if the word contains the specified character.
     * 
     * @param c the character to check for
     * @return true if the word contains the character, false otherwise
     */
    public boolean contains(char c) {
        for (char ch : characters) {
            if (ch == c) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the provided guess matches the word exactly.
     * 
     * @param guess the guessed characters as a char array
     * @return true if the guess matches the word exactly, false otherwise
     */
    public boolean isCorrect(char[] guess) {
        return Arrays.equals(characters, guess);
    }

    /**
     * Analyzes a guess and returns feedback information.
     * The feedback uses the following symbols:
     * - '+' indicates the character is correct and in the right position
     * - '?' indicates the character is in the word but in the wrong position
     * - 'X' indicates the character is not in the word
     * 
     * This method properly handles repeated characters by tracking which characters
     * have been used for exact matches first, then for position matches.
     * 
     * @param guess the guessed word as a string
     * @return a string containing feedback symbols for each character position
     */
    public String getInfo(String guess) {
        char[] guessArray = guess.toCharArray();
        char[] result = new char[guessArray.length];
        boolean[] wordUsed = new boolean[characters.length];
        boolean[] guessUsed = new boolean[guessArray.length];
        
        System.out.println("\n\nWord: " + word);
        System.out.println("\n\nGuess: " + guess);

        // First pass: mark exact matches
        for (int i = 0; i < guessArray.length && i < characters.length; i++) {
            char currentGuess = guessArray[i];
            System.out.println("Evaluating current char from guess to word: " + currentGuess + "->" + characters[i]);
            if (characters[i] == currentGuess) {
                result[i] = '+';
                wordUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        // Second pass: mark position matches for remaining characters
        for (int i = 0; i < guessArray.length; i++) {
            if (!guessUsed[i]) {
                char currentGuess = guessArray[i];
                boolean found = false;
                
                // Look for this character in unused positions of the word
                for (int j = 0; j < characters.length; j++) {
                    if (!wordUsed[j] && characters[j] == currentGuess) {
                        result[i] = '?';
                        wordUsed[j] = true;
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    result[i] = 'X';
                }
            }
        }

        return new String(result);
    }
}
