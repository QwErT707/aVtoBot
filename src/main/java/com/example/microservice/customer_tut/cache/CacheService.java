package com.example.microservice.customer_tut.cache;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;

public interface CacheService {
    <T>Optional<T> get(String key, Class<T> type);
    void put(String key, Object value, Duration ttl);
    void put(String key, Object value);
    boolean putIfAbsent(String key, Object value, Duration ttl);
    void evict(String key);
    void evictPattern(String pattern);
    <T> T getOrElse(String key, Class<T> type, Callable<T> loader, Duration ttl);
    boolean hasKey(String key);
}
