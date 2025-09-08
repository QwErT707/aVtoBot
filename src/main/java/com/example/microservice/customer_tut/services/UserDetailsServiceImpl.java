package com.example.microservice.customer_tut.services;

import com.example.microservice.customer_tut.cache.CacheManager;
import com.example.microservice.customer_tut.config.CacheConfig;
import com.example.microservice.customer_tut.model.User;
import com.example.microservice.customer_tut.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    public final UserRepository userRepository;
    public final CacheManager cacheManager;

    public UserDetailsServiceImpl(UserRepository userRepository, CacheManager cacheManager) {
        this.userRepository = userRepository;
        this.cacheManager = cacheManager;
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
     return cacheManager.getCache(CacheConfig.CacheNames.USER_DETAILS)
             .getOrElse("userdetails:"+username, UserDetails.class,
                     ()->loadUserFromDatabase(username),
                     Duration.ofMinutes(30));
    }

    private UserDetails loadUserFromDatabase(String username) {
        User user=userRepository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("User Not Found with username: "+ username));
        return UserDetailsImpl.build(user);
    }
    public void evictUserFromCache(String username){
        cacheManager.evict(CacheConfig.CacheNames.USER_DETAILS, "userdatails:" + username);
    }
}
