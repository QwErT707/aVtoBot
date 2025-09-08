package com.example.microservice.customer_tut.cache.impl;

import com.example.microservice.customer_tut.cache.CacheService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

@Service
//@Profile("redis")
public class RedisCacheService{
    //add implements and uncomment interface methods
//        implements CacheService {
//    private final RedisTemplate<String, Object> redisTemp;
//
//    public RedisCacheService(RedisTemplate<String, Object> redisTemp) {
//        this.redisTemp = redisTemp;
//    }
//
//    @Override
//    public <T> Optional<T> get(String key, Class<T> type) {
//        Object value=redisTemp.opsForValue().get(key);
//        return Optional.ofNullable(type.cast(value));
//    }
//
//    @Override
//    public void put(String key, Object value, Duration ttl) {
//        redisTemp.opsForValue().set(key, value, ttl.toMillis(), TimeUnit.MILLISECONDS);
//    }
//
//    @Override
//    public void put(String key, Object value) {
//        redisTemp.opsForValue().set(key, value);
//    }
//
//    @Override
//    public boolean putIfAbsent(String key, Object value, Duration ttl) {
//      Boolean res=redisTemp.opsForValue().setIfAbsent(key, value, ttl.toMillis(), TimeUnit.MILLISECONDS);
//        return Boolean.TRUE.equals(res);
//    }
//
//    @Override
//    public void evict(String key) {
//        redisTemp.delete(key);
//    }
//
//    @Override
//    public void evictPattern(String pattern) {
//        redisTemp.delete(redisTemp.keys(pattern));
//    }
//
//    @Override
//    public <T> T getOrElse(String key, Class<T> type, Callable<T> loader, Duration ttl) {
//
//        Optional<T> cached=get(key,type);
//        if(cached.isPresent()){return cached.get();}
//        try{
//            T value=loader.call();
//            put(key,value,ttl);
//            return value;
//        }catch(Exception e){
//            throw new RuntimeException("Cache loader failed", e);
//        }
//
//    }
//
//    @Override
//    public boolean hasKey(String key) {
//        return Boolean.TRUE.equals(redisTemp.hasKey(key));
//    }
}
