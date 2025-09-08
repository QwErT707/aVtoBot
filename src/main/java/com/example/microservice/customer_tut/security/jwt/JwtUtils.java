package com.example.microservice.customer_tut.security.jwt;

import com.example.microservice.customer_tut.cache.CacheManager;
import com.example.microservice.customer_tut.cache.CacheService;
import com.example.microservice.customer_tut.config.CacheConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import com.example.microservice.customer_tut.services.UserDetailsImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Duration;
import java.util.Date;

@Component
public class JwtUtils {
    private static final Logger logger= LoggerFactory.getLogger(JwtUtils.class);
   public final CacheManager cacheManager;
    private String jwtSecret;
    private int jwtExpirationMs;

    public JwtUtils(CacheManager cacheManager,   @Value("${jwt.secret}")String jwtSecret, @Value("${jwt.expiration}")int jwtExpirationMs) {
        this.cacheManager = cacheManager;
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String generateJwtToken(Authentication authentication){
        UserDetailsImpl userPrincipal=(UserDetailsImpl) authentication.getPrincipal();
        String token=Jwts.builder()
                .setSubject(userPrincipal.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+jwtExpirationMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();

        //cached valid token
        cacheManager.put(CacheConfig.CacheNames.TOKENS, "valid:"+token,
                true,
                Duration.ofMillis(jwtExpirationMs));
        return token;
    }

    public Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parser()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken){
        CacheService tokensCache=cacheManager.getCache(CacheConfig.CacheNames.TOKENS);
        //Checking the cache of invalid tokens
        Boolean isInvalid=tokensCache.get("invalid:"+authToken,
                Boolean.class).orElse(false);
        if(isInvalid){return false;}
        //Checking the cache of invalid tokens
        Boolean isValid=tokensCache.get("valid:"+authToken,
                Boolean.class).orElse(false);
        if(isValid){return true;}
        try{
        Jwts.parser().setSigningKey(key())
                .build()
                .parseClaimsJws(authToken);

        tokensCache.put("valid:" + authToken,true, Duration.ofMillis(jwtExpirationMs));
        return true;
        }catch (Exception e){
            tokensCache.put("invalid:"+authToken, true, Duration.ofMillis(60));
            logger.error("JWT validation failed: {}", e.getMessage());
            return false;
        }

    }
}
//private static final Logger logger= LoggerFactory.getLogger(JwtUtils.class);
//@Value("${jwt.secret}")
//private String jwtSecret;
//
//@Value("${jwt.expiration}")
//private int jwtExpirationMs;
//
//public String generateJwtToken(Authentication authentication){
//    UserDetailsImpl userPrincipal=(UserDetailsImpl) authentication.getPrincipal();
//    return Jwts.builder()
//            .setSubject((userPrincipal).getUsername())
//            .setIssuedAt(new Date())
//            .setExpiration(new Date((new Date()).getTime()+jwtExpirationMs))
//            .signWith(key(), SignatureAlgorithm.HS256)
//            .compact();
//}
//
//public Key key(){
//    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
//}
//public String getUserNameFromJwtToken(String token) {
//    return Jwts.parser()
//            .setSigningKey(key())
//            .build()
//            .parseClaimsJws(token)
//            .getBody()
//            .getSubject();
//}
//
//public boolean validateJwtToken(String authToken){
//    try{
//        Jwts.parser().setSigningKey(key())
//                .build()
//                .parseClaimsJws(authToken);
//        return true;
//    }catch (MalformedJwtException e){
//        logger.error("Invalid JWT token: {}", e.getMessage());
//    }catch (ExpiredJwtException e){
//        logger.error("JWT token is expired: {}", e.getMessage());
//    }catch (UnsupportedJwtException e){
//        logger.error("JWT token is unsupported: {}", e.getMessage());
//    }catch (IllegalArgumentException e){
//        logger.error("JWT cliams string is empty: {}", e.getMessage());
//    }
//    return false;
//}