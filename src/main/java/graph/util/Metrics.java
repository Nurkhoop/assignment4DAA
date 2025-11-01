package graph.util;

/** Simple interface gor Graph methods */
public interface Metrics {
    void start();
    void stop();
    void inc(String key);
}
