package org.example;


public class RateLimiter {

    private final int rateLimit;
    private long currentWindow;
    private int requestCount;

    public RateLimiter(int rateLimit)
    {
        if (rateLimit <= 0)
        {
            throw new IllegalArgumentException("Rate Limit must be greater than zero");
        }

        this.rateLimit = rateLimit;
        this.currentWindow = Long.MIN_VALUE;
        this.requestCount = 0;
    }

    public synchronized boolean allowRequest() {

        // The current one-second window
        long now = System.nanoTime() / 1000000000L;

        // We reset the counter when a new window begins
        if (now != currentWindow) {
            currentWindow = now;
            requestCount = 0;
        }

        // Reject if the limit has been reached
        if (requestCount >= rateLimit) {
            return false;
        }

        requestCount++;

        return true;
    }
}

