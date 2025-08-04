package com.sample.qwords.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

/**
 * Security configuration for the Q-Words application.
 * Implements comprehensive security including session management, 
 * security headers, and protection against common web vulnerabilities.
 */
@Configuration
@EnableWebSecurity
@SuppressWarnings("deprecation")
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * Configures HTTP security with comprehensive protection including:
     * - Secure session management
     * - Security headers (XSS, clickjacking, MIME sniffing protection)
     * - Content Security Policy
     * - CSRF protection for forms
     * 
     * @param http the HttpSecurity configuration
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // Configure session management
        http.sessionManagement()
            .sessionFixation().migrateSession()  // Prevent session fixation
            .maximumSessions(1)                   // Limit concurrent sessions
            .maxSessionsPreventsLogin(false);    // Allow new login to invalidate old session
        
        // Configure comprehensive security headers
        http.headers()
            .frameOptions().deny()                // Prevent clickjacking (X-Frame-Options: DENY)
            .contentTypeOptions();                // Prevent MIME sniffing (X-Content-Type-Options: nosniff)
        
        // Add custom security headers
        http.headers().addHeaderWriter((request, response) -> {
            // Add XSS Protection header
            response.addHeader("X-XSS-Protection", "1; mode=block");
            
            // Add Referrer Policy for privacy
            response.addHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            
            // Add Content Security Policy (Enhanced - No external CDNs)
            response.addHeader("Content-Security-Policy", 
                "default-src 'self'; " +
                "script-src 'self' 'unsafe-inline'; " +
                "style-src 'self' 'unsafe-inline'; " +
                "img-src 'self' data:; " +
                "font-src 'self'; " +
                "connect-src 'self'; " +
                "frame-ancestors 'none'; " +
                "base-uri 'self'; " +
                "form-action 'self'");
            
            // Add Permissions Policy (formerly Feature Policy)
            response.addHeader("Permissions-Policy", 
                "geolocation=(), microphone=(), camera=(), payment=()");
            
            // Add HSTS header manually for HTTPS
            response.addHeader("Strict-Transport-Security", 
                "max-age=31536000; includeSubDomains");
        });
        
        // Allow all requests for this simple game application
        http.authorizeRequests()
            .anyRequest().permitAll();
        
        // Enable CSRF protection for forms (more secure than disabled)
        http.csrf()
            .ignoringAntMatchers("/api/**");  // Disable for API endpoints if needed
    }
}
