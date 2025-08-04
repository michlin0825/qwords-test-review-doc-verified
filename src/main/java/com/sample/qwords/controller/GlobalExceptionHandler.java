package com.sample.qwords.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Global exception handler that provides secure error handling
 * without exposing sensitive system information.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles all uncaught exceptions with secure error messaging.
     * Logs full details for debugging while showing generic message to users.
     * 
     * @param e the exception that occurred
     * @param model the Spring model for passing data to the view
     * @return the error view name
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(Exception e, Model model) {
        // Log full exception details for debugging (server-side only)
        logger.error("Application error occurred: {}", e.getMessage(), e);
        
        // Provide generic error message to user (no sensitive information)
        model.addAttribute("error", "An unexpected error occurred. Please try again or contact support if the problem persists.");
        
        return "error";
    }

    /**
     * Handles illegal argument exceptions with user-friendly messages.
     * 
     * @param e the IllegalArgumentException that occurred
     * @param model the Spring model for passing data to the view
     * @return the error view name
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException e, Model model) {
        // Log the exception for debugging
        logger.warn("Invalid input provided: {}", e.getMessage());
        
        // Provide user-friendly error message
        model.addAttribute("error", "Invalid input provided. Please check your data and try again.");
        
        return "error";
    }

    /**
     * Handles security exceptions with appropriate messaging.
     * 
     * @param e the SecurityException that occurred
     * @param model the Spring model for passing data to the view
     * @return the error view name
     */
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleSecurityException(SecurityException e, Model model) {
        // Log security exception for monitoring
        logger.error("Security exception occurred: {}", e.getMessage(), e);
        
        // Provide generic security error message
        model.addAttribute("error", "Access denied. Please ensure you have proper permissions.");
        
        return "error";
    }
}
