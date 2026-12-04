package org.example;


public class RateLimiter {

    private final int limit;

    private long currentWindow;
    private int requestCount;

    public RateLimiter(int limit)
    {
        if (limit <= 0)
        {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }

        this.limit = limit;
        this.currentWindow = Long.MIN_VALUE;
        this.requestCount = 0;
    }

    public synchronized boolean allowRequest() {

        // Get the current one-second window
        long now = System.nanoTime() / 1000000000L;

        System.out.println("Now time is "+now);
        System.out.println("Current time is "+currentWindow);

        // Reset counter when a new window begins
        if (now != currentWindow) {
            currentWindow = now;
            requestCount = 0;
        }

        // Reject if the limit has been reached
        if (requestCount >= limit) {
            return false;
        }

        // Allow request and increment counter
        requestCount++;

        return true;
    }
}

