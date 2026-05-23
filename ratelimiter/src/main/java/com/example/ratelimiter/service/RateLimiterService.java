package com.example.ratelimiter.service;

import com.example.ratelimiter.model.TokenBucket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    @Value("${rate-limiter.capacity}")
    private long capacity;

    @Value("${rate-limiter.refill-rate}")
    private long refillRate;

    @Value("${rate-limiter.refill-unit}")
    private String refillUnit;

    private long getRefillIntervalMillis() {
        // Convert refill unit to milliseconds
        return switch (refillUnit.toLowerCase()) {
            case "seconds" -> 1000;
            case "minutes" -> 60 * 1000;
            case "hours" -> 60 * 60 * 1000;
            default -> 60 * 1000; // default minutes
        };
    }

    public boolean isAllowed(String clientId) {
        TokenBucket bucket = buckets.computeIfAbsent(clientId,
                k -> new TokenBucket(capacity, refillRate, getRefillIntervalMillis()));
        return bucket.tryConsume();
    }
}