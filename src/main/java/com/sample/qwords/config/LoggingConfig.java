package com.sample.qwords.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.annotation.PostConstruct;

/**
 * Logging configuration to ensure secure logging practices
 * and prevent information disclosure through logs.
 */
@Configuration
public class LoggingConfig {

    private static final Logger logger = LoggerFactory.getLogger(LoggingConfig.class);

    @Value("${logging.level.root:WARN}")
    private String rootLogLevel;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    /**
     * Validates logging configuration on startup to ensure
     * production environments don't have debug logging enabled.
     */
    @PostConstruct
    public void validateLoggingConfiguration() {
        logger.info("Initializing logging configuration for profile: {}", activeProfile);
        
        // Warn if debug logging is enabled in production-like environments
        if (isProductionLikeEnvironment() && isDebugLoggingEnabled()) {
            logger.warn("WARNING: Debug logging is enabled in production environment. " +
                       "This may expose sensitive information in logs.");
        }
        
        logger.info("Logging configuration validated. Root log level: {}", rootLogLevel);
    }

    /**
     * Checks if the current environment is production-like.
     * 
     * @return true if production-like environment
     */
    private boolean isProductionLikeEnvironment() {
        return activeProfile.contains("prod") || 
               activeProfile.contains("production") || 
               activeProfile.contains("staging");
    }

    /**
     * Checks if debug logging is enabled.
     * 
     * @return true if debug logging is enabled
     */
    private boolean isDebugLoggingEnabled() {
        return "DEBUG".equalsIgnoreCase(rootLogLevel) || 
               "TRACE".equalsIgnoreCase(rootLogLevel);
    }

    /**
     * Production-specific logging configuration.
     * Ensures minimal logging in production environments.
     */
    @Configuration
    @Profile("prod")
    static class ProductionLoggingConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(ProductionLoggingConfig.class);
        
        @PostConstruct
        public void configureProductionLogging() {
            logger.info("Production logging configuration active - minimal logging enabled");
            
            // Set system properties to ensure secure logging
            System.setProperty("logging.level.org.springframework.security", "ERROR");
            System.setProperty("logging.level.org.springframework.boot.autoconfigure.security", "ERROR");
            System.setProperty("server.error.include-stacktrace", "never");
            System.setProperty("server.error.include-message", "never");
        }
    }

    /**
     * Development-specific logging configuration.
     * Allows more verbose logging for debugging.
     */
    @Configuration
    @Profile({"local", "dev", "development"})
    static class DevelopmentLoggingConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(DevelopmentLoggingConfig.class);
        
        @PostConstruct
        public void configureDevelopmentLogging() {
            logger.info("Development logging configuration active - verbose logging enabled");
        }
    }
}
