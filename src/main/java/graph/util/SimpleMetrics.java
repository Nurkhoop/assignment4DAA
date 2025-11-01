package graph.util;

import java.util.*;

/**
 * Simple metrics class to count events and measure execution time.
 */
public class SimpleMetrics implements Metrics {
    private Map<String, Integer> counters = new HashMap<>();
    public long startTime, endTime; // store time in nanoseconds

    /** Start timer */
    public void start() { startTime = System.nanoTime(); }

    /** Stop timer */
    public void stop() { endTime = System.nanoTime(); }

    /** Increment counter for a key */
    public void inc(String key) {
        counters.put(key, counters.getOrDefault(key, 0) + 1);
    }

    /** Get counter value */
    public int getCount(String key) {
        return counters.getOrDefault(key, 0);
    }
}
