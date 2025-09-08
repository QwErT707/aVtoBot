package com.example.microservice.customer_tut.cache.impl;

import com.example.microservice.customer_tut.cache.CacheService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

@Service
@Profile("caffeine | default")
public class CaffeineCacheService implements CacheService {
    private final Cache<String, Object> cache;

    public CaffeineCacheService() {
        this.cache = Caffeine.newBuilder()
                .initialCapacity(1000)
                .maximumSize(10000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
        .expireAfterAccess(15, TimeUnit.MINUTES)
                .recordStats()
                .build();
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        Object value=cache.getIfPresent(key);
        return Optional.ofNullable(type.cast(value));
    }

    @Override
    public void put(String key, Object value, Duration ttl) {
        cache.put(key,value);
    }

    @Override
    public void put(String key, Object value) {
        cache.put(key,value);
    }

    @Override
    public boolean putIfAbsent(String key, Object value, Duration ttl) {
        // Caffeine doesn't have native putIfAbsent with TTL
        Object existing=cache.getIfPresent(key);
        if(existing==null){cache.put(key, value);return true;}
        return false;
    }

    @Override
    public void evict(String key) {
        cache.invalidate(key);
    }

    @Override
    public void evictPattern(String pattern) {
        // Caffeine doesn't support pattern matching natively
        cache.asMap().keySet().removeIf(key->key.matches(pattern));
    }

    @Override
    public <T> T getOrElse(String key, Class<T> type, Callable<T> loader, Duration ttl) {
        return type.cast(cache.get(key, k->{
            try{return loader.call();}catch (Exception e){throw new RuntimeException("CAche loader failed", e);}
        }));
    }

    @Override
    public boolean hasKey(String key) {
        return cache.getIfPresent(key)!=null;
    }
}
