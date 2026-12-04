# Thread-Safe Rate Limiter

## Problem Statement

Implemented a thread-safe rate limiter in Java that restricts the number of successful requests to a configurable limit (N) within a one-second time window.

The "allowRequest()" method returns:

- "true" if the request is within the configured limit.
- "false" if the limit has already been reached in the current second.

## Implementation

It maintains:

- "limit": Maximum number of allowed requests per second.
- "currentWindow": Tracks the current one-second time window.
- "requestCount": Tracks the number of successful requests in the current window.

The current time window is calculated using "System.nanoTime()", which provides monotonic time measurement.

When a new one-second window begins, the request counter is reset to zero.

## Thread Safety

The "allowRequest()" method is declared "synchronized".

This ensures that only one thread can execute the method at a time. Checking the current window, resetting the counter, checking the limit, and incrementing the request count happen atomically with respect to other threads using the same limiter instance.

This prevents race conditions and ensures that concurrent requests cannot exceed the configured limit within a fixed one-second window.

## Testing

The "RateLimiterTest" class contains two test scenarios:

1. **Sequential Testing**

   - Verifies that requests are allowed until the configured limit is reached.
   - Verifies that additional requests are rejected.
   - Verifies that requests are allowed again after the next time window begins.

2. **Concurrent Testing**

   - Uses an "ExecutorService" with 50 worker threads.
   - Uses "CountDownLatch" to start multiple threads simultaneously.
   - Verifies that the number of successful requests does not exceed the configured limit in an observed time window.

