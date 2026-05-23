package com.example.ratelimiter.model;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Token bucket for a single client.
 * Thread-safe using AtomicLong and synchronized refill check.
 */
public class TokenBucket {
    private final long capacity;          // Max tokens
    private final long refillRate;         // Tokens per refill period
    private final long refillIntervalMillis; // Refill period in ms
    private final AtomicLong tokens;             // Current tokens
    private Instant lastRefillTime;         // Last refill timestamp

    public TokenBucket(long capacity, long refillRate, long refillIntervalMillis) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.refillIntervalMillis = refillIntervalMillis;
        this.tokens = new AtomicLong(capacity); // Start full
        this.lastRefillTime = Instant.now();
    }

    /**
     * Try to consume one token.
     * @return true if allowed, false if rate limited
     */
    public synchronized boolean tryConsume() {
        refill();
        if (tokens.get() > 0) {
            tokens.decrementAndGet();
            return true;
        }
        return false;
    }

    /**
     * Refill tokens based on elapsed time.
     */
    private void refill() {
        Instant now = Instant.now();
        long millisSinceLastRefill = now.toEpochMilli() - lastRefillTime.toEpochMilli();
        if (millisSinceLastRefill > refillIntervalMillis) {
            long intervals = millisSinceLastRefill / refillIntervalMillis;
            long newTokens = intervals * refillRate;
            long currentTokens = tokens.get();
            long updatedTokens = Math.min(capacity, currentTokens + newTokens);
            tokens.set(updatedTokens);
            lastRefillTime = now;
        }
    }
}