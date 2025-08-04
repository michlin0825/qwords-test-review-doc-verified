package com.sample.qwords.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Rate limiting configuration to prevent brute force attacks
 * and excessive resource consumption.
 */
@Configuration
public class RateLimitingConfig implements WebMvcConfigurer {

    @Bean
    public RateLimitingInterceptor rateLimitingInterceptor() {
        return new RateLimitingInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitingInterceptor())
                .addPathPatterns("/game", "/")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/actuator/**");
    }

    /**
     * Rate limiting interceptor that tracks requests per IP address
     * and implements sliding window rate limiting.
     */
    public static class RateLimitingInterceptor implements HandlerInterceptor {

        private static final Logger logger = LoggerFactory.getLogger(RateLimitingInterceptor.class);

        // Rate limiting configuration
        private static final int MAX_REQUESTS_PER_MINUTE = 30;
        private static final int MAX_REQUESTS_PER_HOUR = 300;
        private static final long MINUTE_IN_MILLIS = 60 * 1000;
        private static final long HOUR_IN_MILLIS = 60 * 60 * 1000;
        private static final long CLEANUP_INTERVAL = 5 * 60 * 1000; // 5 minutes

        // Thread-safe storage for rate limiting data
        private final ConcurrentHashMap<String, ClientRateData> clientData = new ConcurrentHashMap<>();
        private volatile long lastCleanup = System.currentTimeMillis();

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            String clientIP = getClientIP(request);
            long currentTime = System.currentTimeMillis();

            // Periodic cleanup of old entries
            if (currentTime - lastCleanup > CLEANUP_INTERVAL) {
                cleanupOldEntries(currentTime);
                lastCleanup = currentTime;
            }

            // Get or create client rate data
            ClientRateData rateData = clientData.computeIfAbsent(clientIP, k -> new ClientRateData());

            // Check rate limits
            if (isRateLimited(rateData, currentTime)) {
                logger.warn("Rate limit exceeded for IP: {} (requests in last minute: {}, hour: {})", 
                           clientIP, rateData.getRequestsInLastMinute(currentTime), 
                           rateData.getRequestsInLastHour(currentTime));

                response.setStatus(429); // Too Many Requests
                response.setHeader("Retry-After", "60");
                response.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS_PER_MINUTE));
                response.setHeader("X-RateLimit-Remaining", "0");
                response.setHeader("X-RateLimit-Reset", String.valueOf((currentTime + MINUTE_IN_MILLIS) / 1000));
                response.getWriter().write("{\"error\":\"Rate limit exceeded. Please try again later.\"}");
                return false;
            }

            // Record the request
            rateData.recordRequest(currentTime);

            // Add rate limit headers for client information
            int remainingRequests = Math.max(0, MAX_REQUESTS_PER_MINUTE - rateData.getRequestsInLastMinute(currentTime));
            response.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS_PER_MINUTE));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(remainingRequests));
            response.setHeader("X-RateLimit-Reset", String.valueOf((currentTime + MINUTE_IN_MILLIS) / 1000));

            return true;
        }

        /**
         * Extracts client IP address from request, considering proxy headers.
         */
        private String getClientIP(HttpServletRequest request) {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }

            String xRealIP = request.getHeader("X-Real-IP");
            if (xRealIP != null && !xRealIP.isEmpty()) {
                return xRealIP;
            }

            return request.getRemoteAddr();
        }

        /**
         * Checks if the client has exceeded rate limits.
         */
        private boolean isRateLimited(ClientRateData rateData, long currentTime) {
            int requestsInLastMinute = rateData.getRequestsInLastMinute(currentTime);
            int requestsInLastHour = rateData.getRequestsInLastHour(currentTime);

            return requestsInLastMinute >= MAX_REQUESTS_PER_MINUTE || 
                   requestsInLastHour >= MAX_REQUESTS_PER_HOUR;
        }

        /**
         * Removes old entries to prevent memory leaks.
         */
        private void cleanupOldEntries(long currentTime) {
            clientData.entrySet().removeIf(entry -> {
                ClientRateData data = entry.getValue();
                return data.getLastRequestTime() < (currentTime - HOUR_IN_MILLIS);
            });
            
            logger.debug("Cleaned up old rate limiting entries. Current entries: {}", clientData.size());
        }
    }

    /**
     * Thread-safe data structure to track client request rates.
     */
    private static class ClientRateData {
        private static final long MINUTE_IN_MILLIS = 60 * 1000;
        private static final long HOUR_IN_MILLIS = 60 * 60 * 1000;
        
        private final AtomicLong lastRequestTime = new AtomicLong(0);
        private final AtomicInteger requestsInCurrentMinute = new AtomicInteger(0);
        private final AtomicInteger requestsInCurrentHour = new AtomicInteger(0);
        private final AtomicLong currentMinuteStart = new AtomicLong(0);
        private final AtomicLong currentHourStart = new AtomicLong(0);

        public void recordRequest(long currentTime) {
            lastRequestTime.set(currentTime);

            // Update minute counter
            long minuteStart = currentMinuteStart.get();
            if (currentTime - minuteStart >= MINUTE_IN_MILLIS) {
                if (currentMinuteStart.compareAndSet(minuteStart, currentTime)) {
                    requestsInCurrentMinute.set(1);
                } else {
                    requestsInCurrentMinute.incrementAndGet();
                }
            } else {
                requestsInCurrentMinute.incrementAndGet();
            }

            // Update hour counter
            long hourStart = currentHourStart.get();
            if (currentTime - hourStart >= HOUR_IN_MILLIS) {
                if (currentHourStart.compareAndSet(hourStart, currentTime)) {
                    requestsInCurrentHour.set(1);
                } else {
                    requestsInCurrentHour.incrementAndGet();
                }
            } else {
                requestsInCurrentHour.incrementAndGet();
            }
        }

        public int getRequestsInLastMinute(long currentTime) {
            long minuteStart = currentMinuteStart.get();
            if (currentTime - minuteStart >= MINUTE_IN_MILLIS) {
                return 0;
            }
            return requestsInCurrentMinute.get();
        }

        public int getRequestsInLastHour(long currentTime) {
            long hourStart = currentHourStart.get();
            if (currentTime - hourStart >= HOUR_IN_MILLIS) {
                return 0;
            }
            return requestsInCurrentHour.get();
        }

        public long getLastRequestTime() {
            return lastRequestTime.get();
        }
    }
}
