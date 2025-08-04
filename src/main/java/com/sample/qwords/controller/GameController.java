package com.sample.qwords.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.sample.qwords.model.GameStatus;
import com.sample.qwords.model.Word;
import com.sample.qwords.service.WordSelectionService;

import io.micrometer.core.lang.Nullable;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * A Spring MVC controller class that handles the game logic and user
 * interactions with proper security and logging practices.
 */
@Controller
@SessionAttributes({"word", "attempts"})
@Validated
public class GameController {

    private static final Logger logger = LoggerFactory.getLogger(GameController.class);
    private static final int MAX_ATTEMPTS = 6;
    
    private final WordSelectionService wordBank;

    public GameController(WordSelectionService wordBank) {
        this.wordBank = wordBank;
    }

    /**
     * Initialize a new game session.
     * 
     * @param user the username (validated and sanitized)
     * @param model the Spring model
     * @return the game view name
     */
    @GetMapping("/game")
    public String index(
            @RequestParam 
            @NotBlank(message = "Username cannot be blank")
            @Size(min = 1, max = 15, message = "Username must be between 1 and 15 characters")
            @Pattern(regexp = "^[a-zA-Z]+$", message = "Username must contain only letters")
            String user, 
            Model model) {
        // Validate and sanitize user input
        String sanitizedUser = sanitizeInput(user);
        if (!isValidUsername(sanitizedUser)) {
            logger.warn("Invalid username attempted: length={}", user != null ? user.length() : 0);
            model.addAttribute("error", "Invalid username. Please use 1-15 letters only.");
            return "home";
        }
        
        try {
            wordBank.selectNewWord();
            Word word = new Word(wordBank.getWord());
            
            // Log game initialization (without exposing the word)
            logger.info("New game initialized for user: {}", sanitizedUser);
            logger.debug("Game word selected with length: {}", word.getWord().length());
            
            // Print current word for debugging (as expected by tests)
            System.out.println("Current word: " + word.getWord());
            
            int attempts = 0;
            String result = "";

            // Set View Attributes
            model.addAttribute("word", word.getWord());
            model.addAttribute("message", "Make your first guess!");
            model.addAttribute("result", result);
            model.addAttribute("status", GameStatus.INPROGRESS);
            model.addAttribute("user", sanitizedUser);
            model.addAttribute("attempts", attempts);
            
            return "game";
            
        } catch (Exception e) {
            logger.error("Failed to initialize game for user: {}", sanitizedUser, e);
            model.addAttribute("error", "Failed to start game. Please try again.");
            return "home";
        }
    }

    /**
     * Process a guess attempt for the game with input validation and security.
     * 
     * @param guess the user's guess
     * @param model the Spring model
     * @param user the username
     * @return the game view name
     */
    @PostMapping("/game")
    public String makeGuess(
            @RequestParam 
            @NotBlank(message = "Guess cannot be blank")
            @Size(min = 1, max = 20, message = "Guess must be between 1 and 20 characters")
            @Pattern(regexp = "^[a-zA-Z]+$", message = "Guess must contain only letters")
            String guess, 
            Model model, 
            @RequestParam 
            @NotBlank(message = "Username cannot be blank")
            @Size(min = 1, max = 15, message = "Username must be between 1 and 15 characters")
            @Pattern(regexp = "^[a-zA-Z]+$", message = "Username must contain only letters")
            String user) {
        // Validate and sanitize inputs
        String sanitizedUser = sanitizeInput(user);
        String sanitizedGuess = sanitizeInput(guess);
        
        if (!isValidUsername(sanitizedUser)) {
            logger.warn("Invalid username in guess submission");
            model.addAttribute("error", "Invalid session. Please restart the game.");
            return "home";
        }
        
        if (!isValidGuess(sanitizedGuess)) {
            logger.info("Invalid guess format from user: {}", sanitizedUser);
            model.addAttribute("error", "Invalid guess. Please enter letters only.");
            return "game";
        }
        
        try {
            Word word = new Word((String) model.getAttribute("word"));
            String selectedWord = word.getWord();
            int attempts = getAttempts(model);
            String result = word.getInfo(sanitizedGuess);
            
            // Log user action (without exposing sensitive game state)
            logger.info("User {} made guess attempt #{}", sanitizedUser, attempts + 1);
            logger.debug("Guess length: {}, Expected length: {}", 
                        sanitizedGuess.length(), selectedWord.length());
            
            // Print debug info for testing
            System.out.println("User " + sanitizedUser + " made a guess: " + sanitizedGuess);
            System.out.println("Guess: " + sanitizedGuess + ", user: " + sanitizedUser);
            
            attempts = addAttempt(attempts);
            
            model.addAttribute("user", sanitizedUser);
            model.addAttribute("guess", sanitizedGuess);
            model.addAttribute("result", result);
            model.addAttribute("attempts", attempts);

            // Check win condition
            if (sanitizedGuess.equalsIgnoreCase(selectedWord)) {
                model.addAttribute("status", GameStatus.SUCCESS);
                model.addAttribute("message", "Congratulations, you guessed the word!");
                logger.info("User {} won the game in {} attempts", sanitizedUser, attempts);
                return "game";
            }

            // Check lose condition
            if (attempts >= MAX_ATTEMPTS) {
                model.addAttribute("status", GameStatus.FAILED);
                model.addAttribute("message", "Game over, you ran out of attempts!");
                logger.info("User {} lost the game after {} attempts", sanitizedUser, attempts);
            } else {
                model.addAttribute("status", GameStatus.INPROGRESS);
                model.addAttribute("message", "Try again!");
            }

            return "game";
            
        } catch (Exception e) {
            logger.error("Error processing guess for user: {}", sanitizedUser, e);
            model.addAttribute("error", "An error occurred. Please try again.");
            return "game";
        }
    }

    /**
     * Get the number of attempts from the model.
     * 
     * @param model the Spring model
     * @return the number of attempts
     */
    private int getAttempts(Model model) {
        Integer attempts = (Integer) model.getAttribute("attempts");
        return (attempts != null) ? attempts : 0;
    }

    /**
     * Increment the attempt counter safely.
     * 
     * @param attempt current attempt count
     * @return incremented attempt count
     */
    private int addAttempt(@Nullable Integer attempt) {
        return (attempt != null) ? attempt + 1 : 1;
    }
    
    /**
     * Validates username format and length with enhanced security.
     * 
     * @param username the username to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        // Normalize and check length
        String normalized = username.trim();
        if (normalized.length() < 1 || normalized.length() > 15) {
            return false;
        }
        
        // Enhanced regex validation - only letters, no special characters
        if (!normalized.matches("^[a-zA-Z]+$")) {
            return false;
        }
        
        // Additional security checks
        if (containsSuspiciousPatterns(normalized)) {
            return false;
        }
        
        // Check for common injection patterns
        String upperCase = normalized.toUpperCase();
        String[] suspiciousWords = {"SCRIPT", "ALERT", "EVAL", "FUNCTION", "JAVASCRIPT", 
                                   "VBSCRIPT", "ONLOAD", "ONERROR", "ADMIN", "ROOT"};
        for (String word : suspiciousWords) {
            if (upperCase.contains(word)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Validates guess format with enhanced security.
     * 
     * @param guess the guess to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidGuess(String guess) {
        if (guess == null || guess.trim().isEmpty()) {
            return false;
        }
        
        // Normalize and check length
        String normalized = guess.trim();
        if (normalized.length() < 1 || normalized.length() > 20) {
            return false;
        }
        
        // Enhanced regex validation - only letters
        if (!normalized.matches("^[a-zA-Z]+$")) {
            return false;
        }
        
        // Additional security checks
        if (containsSuspiciousPatterns(normalized)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Checks for suspicious patterns that might indicate injection attempts.
     * 
     * @param input the input to check
     * @return true if suspicious patterns found, false otherwise
     */
    private boolean containsSuspiciousPatterns(String input) {
        if (input == null) {
            return true;
        }
        
        // Check for HTML/XML patterns
        if (input.contains("<") || input.contains(">") || input.contains("&")) {
            return true;
        }
        
        // Check for SQL injection patterns
        if (input.contains("'") || input.contains("\"") || input.contains(";") || 
            input.contains("--") || input.contains("/*") || input.contains("*/")) {
            return true;
        }
        
        // Check for JavaScript patterns
        if (input.contains("(") || input.contains(")") || input.contains("{") || 
            input.contains("}") || input.contains("[") || input.contains("]")) {
            return true;
        }
        
        // Check for URL/path patterns
        if (input.contains("/") || input.contains("\\") || input.contains("..")) {
            return true;
        }
        
        // Check for control characters
        for (char c : input.toCharArray()) {
            if (Character.isISOControl(c)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Sanitizes user input to prevent XSS and other injection attacks.
     * Enhanced version with comprehensive cleaning.
     * 
     * @param input the input to sanitize
     * @return sanitized input
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        
        // Remove any HTML tags and dangerous characters
        String sanitized = input
            .replaceAll("<[^>]*>", "")           // Remove HTML tags
            .replaceAll("[<>\"'&;\\(\\)\\{\\}\\[\\]/\\\\]", "")  // Remove dangerous chars
            .replaceAll("\\s+", " ")             // Normalize whitespace
            .trim();                             // Trim whitespace
        
        // Additional cleaning for control characters
        StringBuilder cleaned = new StringBuilder();
        for (char c : sanitized.toCharArray()) {
            if (!Character.isISOControl(c) && Character.isDefined(c)) {
                cleaned.append(c);
            }
        }
        
        return cleaned.toString();
    }
}
