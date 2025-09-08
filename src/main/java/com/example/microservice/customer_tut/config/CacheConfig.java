package com.example.microservice.customer_tut.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {
    public static class CacheNames{
        public static final String USERS="users";
        public static final String ROLES="roles";
        public static final String TOKENS="tokens";
        public static final String USER_DETAILS="userDetails";
        public static final String SESSIONS="sessions";
    }

    @Bean
    @Primary
    public CacheManager springCacheManager(){
        CaffeineCacheManager cacheManager=new CaffeineCacheManager();
        cacheManager.setCaffeine(caffeineCacheBuilder());
        cacheManager.setCacheNames(List.of(
                CacheNames.USERS,
                CacheNames.ROLES,
                CacheNames.TOKENS,
                CacheNames.USER_DETAILS,
                CacheNames.SESSIONS
        ));
        return cacheManager;
    }

    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(1000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .expireAfterAccess(15, TimeUnit.MINUTES)
                .recordStats();
    }
    @Bean
    public Caffeine<Object, Object> userCacheConfig(){
        return Caffeine.newBuilder()
                .maximumSize(5000)
                .expireAfterWrite(1, TimeUnit.HOURS);
    }

    @Bean
    public Caffeine<Object, Object> tokenCacheConfig(){
        return Caffeine.newBuilder()
                .maximumSize(10000)
                .expireAfterWrite(24, TimeUnit.HOURS);
    }
}
