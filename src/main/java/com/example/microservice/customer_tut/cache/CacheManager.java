package com.example.microservice.customer_tut.cache;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class CacheManager {
    private final Map<String, CacheService> caches=new ConcurrentHashMap<>();
    private final CacheService defaultCacheServices;

    public CacheManager(CacheService defaultCacheServices) {
        this.defaultCacheServices = defaultCacheServices;
    }

    public CacheService getCache(String cacheName) {
        return caches.computeIfAbsent(cacheName, name->defaultCacheServices);
    }
    public <T> T get(String cacheName, String key, Class<T> type){
        return getCache(cacheName).get(key, type).orElse(null);
    }
    public void put(String cacheName, String key, Object value, Duration ttl){
        getCache(cacheName).put(key, value,ttl);
    }
    public void put(String cacheName, String key, Object value){
        getCache(cacheName).put(key, value);
    }
    public void evict(String cacheName, String key){
        getCache(cacheName).evict(key);
    }
    public void clearCache(String cacheName){
//        For Caffeine, we cant clear specific cache easily
//                For Redis, we could use different databases or namespaces
    }
}
