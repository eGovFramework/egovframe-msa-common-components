package egovframework.com.uat.uia.token;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Redis 토큰 저장소 (refreshToken 만료 시각과 동일한 TTL 적용)
 */
@Service
public class AuthorizeTokenService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RedisTemplate<String, AuthorizeToken> authRedisTemplate;
    private final RedisTemplate<String, String> tokenRedisTemplate;

    public AuthorizeTokenService(RedisTemplate<String, AuthorizeToken> authRedisTemplate, RedisTemplate<String, String> tokenRedisTemplate) {
        this.authRedisTemplate = authRedisTemplate;
        this.tokenRedisTemplate = tokenRedisTemplate;
    }

    public AuthorizeToken findToken(String username) {
        return authRedisTemplate.opsForValue().get(username);
    }

    public void saveToken(String username, String tokenKey, String refreshToken, String expiration) {
        long ttlMillis = Long.parseLong(expiration);
        String regDate = LocalDateTime.now().format(DATE_FORMAT);
        String expDate = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(System.currentTimeMillis() + ttlMillis), ZoneId.systemDefault()).format(DATE_FORMAT);
        AuthorizeToken authorizeToken = new AuthorizeToken(username, tokenKey, refreshToken, regDate, expDate);
        authRedisTemplate.opsForValue().set(username, authorizeToken, Duration.ofMillis(ttlMillis));
    }

    public void deleteToken(String username) {
        authRedisTemplate.delete(username);
    }

    public void saveTokenById(String tokenKey, String username, String expiration) {
        tokenRedisTemplate.opsForValue().set(tokenKey, username, Duration.ofMillis(Long.parseLong(expiration)));
    }

    public void deleteTokenById(String tokenKey) {
        tokenRedisTemplate.delete(tokenKey);
    }

}
