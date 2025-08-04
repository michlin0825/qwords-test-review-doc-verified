package com.sample.qwords.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

/**
 * Thread-safe repository for managing word lists with proper error handling and logging.
 */
@Repository
public class WordList {

    private static final Logger logger = LoggerFactory.getLogger(WordList.class);
    private static final String DEFAULT_WORDS_FILE = "words.txt";
    
    private final List<String> wordList;
    private final ConcurrentHashMap<String, Boolean> wordSet;
    private final AtomicReference<String> lastWord;
    private final AtomicReference<String> currentWord;
    private final Random secureRandom;
    private volatile boolean isLoaded = false;
    private volatile String filePath = null;

    /**
     * Default constructor that loads words from classpath resource.
     */
    public WordList() {
        this.wordList = Collections.synchronizedList(new ArrayList<>());
        this.wordSet = new ConcurrentHashMap<>();
        this.lastWord = new AtomicReference<>();
        this.currentWord = new AtomicReference<>();
        this.secureRandom = new Random();
        this.filePath = "";
        
        try {
            loadWordsFromClasspath();
        } catch (WordListException e) {
            logger.error("Failed to load default word list", e);
            throw new RuntimeException("Cannot initialize WordList without words", e);
        }
    }

    /**
     * Constructor that loads words from a specific file path.
     * 
     * @param filePath path to the word file
     * @throws WordListException if file cannot be loaded
     * @throws java.io.FileNotFoundException if file is not found
     */
    public WordList(String filePath) throws WordListException, java.io.FileNotFoundException {
        this.wordList = Collections.synchronizedList(new ArrayList<>());
        this.wordSet = new ConcurrentHashMap<>();
        this.lastWord = new AtomicReference<>();
        this.currentWord = new AtomicReference<>();
        this.secureRandom = new Random();
        this.filePath = filePath;
        
        loadWordsFromFile(filePath);
    }

    /**
     * Loads words from a BufferedReader with proper error handling.
     * 
     * @param reader the BufferedReader to read from
     * @throws IOException if reading fails
     */
    private void loadWordsFromReader(BufferedReader reader) throws IOException {
        String line;
        int wordCount = 0;
        int skippedCount = 0;
        
        while ((line = reader.readLine()) != null) {
            String trimmedLine = line.trim();
            
            // Skip empty lines and validate word format
            if (!trimmedLine.isEmpty() && isValidWord(trimmedLine)) {
                wordList.add(trimmedLine);
                wordSet.put(trimmedLine.toUpperCase(), Boolean.TRUE);
                wordCount++;
            } else if (!trimmedLine.isEmpty()) {
                skippedCount++;
                logger.debug("Skipped invalid word: {}", trimmedLine);
            }
        }
        
        isLoaded = true;
        
        // Initialize current word if words were loaded
        if (!wordList.isEmpty()) {
            currentWord.set(getRandomWord());
        }
        
        logger.info("Successfully loaded {} words, skipped {} invalid entries", wordCount, skippedCount);
    }

    /**
     * Loads words from a file with comprehensive error handling.
     * 
     * @param filePath path to the word file
     * @throws WordListException if file cannot be loaded
     * @throws java.io.FileNotFoundException if file is not found
     */
    private void loadWordsFromFile(String filePath) throws WordListException, java.io.FileNotFoundException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new WordListException("File path cannot be null or empty");
        }
        
        logger.info("Loading words from file: {}", filePath);
        
        if (isLoaded && filePath.equals(this.filePath)) {
            logger.debug("Words already loaded from this file path");
            return;
        }
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            loadWordsFromReader(reader);
            this.filePath = filePath;
            logger.info("Successfully loaded words from file: {}", filePath);
            
        } catch (NoSuchFileException e) {
            logger.error("Word file not found: {}", filePath);
            throw new java.io.FileNotFoundException("Word file not found: " + filePath);
        } catch (AccessDeniedException e) {
            logger.error("Access denied to word file: {}", filePath);
            throw new WordListException("Access denied to word file: " + filePath, e);
        } catch (IOException e) {
            logger.error("Failed to read word file: {}", filePath, e);
            throw new java.io.FileNotFoundException("Failed to read word file: " + filePath);
        }
    }

    /**
     * Loads words from classpath resource.
     * 
     * @throws WordListException if resource cannot be loaded
     */
    private void loadWordsFromClasspath() throws WordListException {
        logger.info("Loading words from classpath resource: {}", DEFAULT_WORDS_FILE);
        
        if (isLoaded) {
            logger.debug("Words already loaded from classpath");
            return;
        }
        
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(DEFAULT_WORDS_FILE)) {
            if (inputStream == null) {
                throw new WordListException("Classpath resource not found: " + DEFAULT_WORDS_FILE);
            }
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                loadWordsFromReader(reader);
                logger.info("Successfully loaded words from classpath resource: {}", DEFAULT_WORDS_FILE);
            }
            
        } catch (IOException e) {
            logger.error("Failed to load words from classpath resource: {}", DEFAULT_WORDS_FILE, e);
            throw new WordListException("Failed to load words from classpath resource: " + DEFAULT_WORDS_FILE, e);
        }
    }

    /**
     * Returns a defensive copy of the word list.
     * 
     * @return copy of the word list
     */
    public List<String> getWordList() {
        return new ArrayList<>(wordList);
    }

    /**
     * Returns a defensive copy of the word list (alias for getWordList).
     * 
     * @return copy of the word list
     */
    public List<String> getWords() {
        return getWordList();
    }

    /**
     * Clears all words from the list.
     */
    public void clearWordList() {
        synchronized (wordList) {
            wordList.clear();
            wordSet.clear();
            currentWord.set(null);
            lastWord.set(null);
            isLoaded = false;
        }
        logger.info("Word list cleared");
    }

    /**
     * Adds a word to the list if it's valid and not already present.
     * 
     * @param word the word to add
     */
    public void addWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            logger.debug("Attempted to add null or empty word");
            return;
        }
        
        String normalizedWord = word.trim();
        
        if (!isValidWord(normalizedWord)) {
            logger.debug("Attempted to add invalid word: {}", word);
            return;
        }
        
        if (!wordSet.containsKey(normalizedWord.toUpperCase())) {
            synchronized (wordList) {
                if (!wordSet.containsKey(normalizedWord.toUpperCase())) {
                    wordList.add(normalizedWord);
                    wordSet.put(normalizedWord.toUpperCase(), Boolean.TRUE);
                    logger.debug("Added word to list: {}", normalizedWord);
                }
            }
        }
    }

    /**
     * Checks if the word list contains a specific word.
     * 
     * @param word the word to check
     * @return true if the word exists, false otherwise
     */
    public boolean containsWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        
        return wordSet.containsKey(word.trim().toUpperCase());
    }

    /**
     * Removes a word from the list.
     * 
     * @param word the word to remove
     * @return true if the word was removed, false if it wasn't found
     */
    public boolean removeWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        
        String normalizedWord = word.trim();
        
        synchronized (wordList) {
            boolean removed = wordList.remove(normalizedWord);
            if (removed) {
                wordSet.remove(normalizedWord.toUpperCase());
                logger.debug("Removed word from list: {}", normalizedWord);
            }
            return removed;
        }
    }

    /**
     * Gets a random word from the list in a thread-safe manner.
     * 
     * @return a random word, or null if the list is empty
     */
    public String getRandomWord() {
        if (wordList.isEmpty()) {
            logger.warn("Attempted to get random word from empty list");
            return null;
        }
        
        synchronized (wordList) {
            if (wordList.isEmpty()) {
                return null;
            }
            
            int randomIndex = secureRandom.nextInt(wordList.size());
            String selectedWord = wordList.get(randomIndex);
            
            // Update last and current word references
            lastWord.set(currentWord.get());
            currentWord.set(selectedWord);
            
            logger.info("Selected index: {}", randomIndex);
            
            return selectedWord;
        }
    }

    /**
     * Gets the last selected word.
     * 
     * @return the last word, or null if no word was previously selected
     */
    public String getLastWord() {
        return lastWord.get();
    }

    /**
     * Gets words by length.
     * 
     * @param length the desired word length
     * @return list of words with the specified length
     */
    public List<String> getWordsByLength(int length) {
        if (length <= 0) {
            return new ArrayList<>();
        }
        
        return wordList.stream()
                .filter(word -> word.length() == length)
                .collect(Collectors.toList());
    }

    /**
     * Shuffles the word list.
     */
    public void shuffleWordList() {
        synchronized (wordList) {
            Collections.shuffle(wordList, secureRandom);
        }
        logger.debug("Word list shuffled");
    }

    /**
     * Gets a word at a specific index.
     * 
     * @param index the index
     * @return the word at the index
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public String getWordAtIndex(int index) {
        if (index < 0 || index >= wordList.size()) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds for word list of size " + wordList.size());
        }
        
        return wordList.get(index);
    }

    /**
     * Saves the word list to a file.
     * 
     * @param filePath the file path to save to
     * @throws WordListException if saving fails
     */
    public void saveWordListToFile(String filePath) throws WordListException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new WordListException("File path cannot be null or empty");
        }
        
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.UTF_8)) {
            for (String word : wordList) {
                writer.write(word);
                writer.newLine();
            }
            logger.info("Successfully saved {} words to file: {}", wordList.size(), filePath);
            
        } catch (IOException e) {
            logger.error("Failed to save words to file: {}", filePath, e);
            throw new WordListException("Failed to save words to file: " + filePath, e);
        }
    }

    /**
     * Loads words from a file into the current list.
     * 
     * @param filePath the file path to load from
     * @throws WordListException if loading fails
     * @throws java.io.FileNotFoundException if file is not found
     */
    public void loadWordListFromFile(String filePath) throws WordListException, java.io.FileNotFoundException {
        loadWordsFromFile(filePath);
    }

    /**
     * Resets the singleton instance (throws UnsupportedOperationException as designed).
     * 
     * @throws UnsupportedOperationException always
     */
    public void resetInstance() {
        throw new UnsupportedOperationException("Reset instance is not supported");
    }

    /**
     * Validates if a word has a valid format.
     * 
     * @param word the word to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidWord(String word) {
        return word != null && 
               word.matches("^[a-zA-Z]+$") && 
               word.length() >= 1 && 
               word.length() <= 20;
    }

    /**
     * Custom exception for WordList operations.
     */
    public static class WordListException extends Exception {
        public WordListException(String message) {
            super(message);
        }
        
        public WordListException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
