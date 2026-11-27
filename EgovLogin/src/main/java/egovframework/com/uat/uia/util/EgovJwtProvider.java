package egovframework.com.uat.uia.util;

import egovframework.com.uat.uia.service.LoginVO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.egovframe.boot.crypto.service.impl.EgovEnvCryptoServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.util.ObjectUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;

@Configuration
@Getter
public class EgovJwtProvider {

    @Value("${org.egovframe.crypto.algorithm}")
    private String cryptoAlgorithm;

    @Value("${token.accessSecret}")
    private String accessSecret;

    @Value("${token.refreshSecret}")
    private String refreshSecret;

    @Value("${token.accessExpiration}")
    private String accessExpiration;

    @Value("${token.refreshExpiration}")
    private String refreshExpiration;

    @Value("${token.cookieSecure:true}")
    private boolean cookieSecure;

    private final EgovEnvCryptoServiceImpl egovEnvCryptoService;

    public EgovJwtProvider(@Qualifier("egovEnvCryptoService") EgovEnvCryptoServiceImpl egovEnvCryptoService) {
        this.egovEnvCryptoService = egovEnvCryptoService;
    }

    public SecretKey getSigningKey(String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String createAccessToken(LoginVO loginVO) {
        SecretKey key = getSigningKey(accessSecret);
        Claims claims = createClaims(loginVO, accessExpiration);
        return Jwts.builder().claims(claims).signWith(key).compact();
    }

    public String createRefreshToken(LoginVO loginVO) {
        SecretKey key = getSigningKey(refreshSecret);
        Claims claims = createClaims(loginVO, refreshExpiration);
        return Jwts.builder().claims(claims).signWith(key).compact();
    }

    public Claims createClaims(LoginVO loginVO, String expiration) {
        ClaimsBuilder builder = Jwts.claims()
                .subject("Token")
                .add("userId", ObjectUtils.isEmpty(loginVO.getUserId()) ? "" : encrypt(loginVO.getUserId()))
                .add("userNm", ObjectUtils.isEmpty(loginVO.getName()) ? "" : encrypt(loginVO.getName()))
                .add("uniqId", ObjectUtils.isEmpty(loginVO.getUniqId()) ? "" : encrypt(loginVO.getUniqId()))
                .add("authLs", ObjectUtils.isEmpty(loginVO.getAuthorList()) ? "" : encrypt(loginVO.getAuthorList()))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + Long.parseLong(expiration)));

        return builder.build();
    }

    public int accessValidateToken(String token) {
        try {
            accessExtractClaims(token);
            return 200;
        } catch (ExpiredJwtException e) {
            return 401;
        } catch (JwtException | IllegalArgumentException e) {
            // 서명 불일치(SignatureException) 포함 위·변조 토큰
            return 400;
        }
    }

    public int refreshValidateToken(String token) {
        try {
            refreshExtractClaims(token);
            return 200;
        } catch (ExpiredJwtException e) {
            return 401;
        } catch (JwtException | IllegalArgumentException e) {
            // 서명 불일치(SignatureException) 포함 위·변조 토큰
            return 400;
        }
    }

    public Claims accessExtractClaims(String token) {
        SecretKey key = getSigningKey(accessSecret);
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public Claims refreshExtractClaims(String token) {
        SecretKey key = getSigningKey(refreshSecret);
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    // refreshToken 의 사용자 ID (암호문)
    public String extractUserId(String token) {
        Object value = refreshExtractClaims(token).get("userId");
        return ObjectUtils.isEmpty(value) ? "" : value.toString();
    }

    // refreshToken 클레임으로 새 accessToken 발급 (권한 목록 authLs 유지)
    public String recreateAccessToken(String refreshToken) {
        Claims refreshClaims = refreshExtractClaims(refreshToken);
        long now = System.currentTimeMillis();
        ClaimsBuilder builder = Jwts.claims()
                .subject("Token")
                .issuedAt(new Date(now))
                .expiration(new Date(now + Long.parseLong(accessExpiration)));
        for (String name : new String[]{"userId", "userNm", "uniqId", "authLs"}) {
            Object value = refreshClaims.get(name);
            builder.add(name, ObjectUtils.isEmpty(value) ? "" : value.toString());
        }
        return Jwts.builder().claims(builder.build()).signWith(getSigningKey(accessSecret)).compact();
    }

    public String encrypt(String s) {
        return egovEnvCryptoService.encrypt(s);
    }

    public String decrypt(String s) {
        return egovEnvCryptoService.decrypt(s);
    }

    public String generateHash(String data) {
        StringBuilder sb = new StringBuilder();
        try {
            MessageDigest messageDigest = MessageDigest.getInstance(cryptoAlgorithm);
            messageDigest.update(generateSalt());
            byte[] bytes = messageDigest.digest(data.getBytes(StandardCharsets.UTF_8));
            for (byte b : bytes) {
                sb.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException e) {
            sb.setLength(0);
        }
        return sb.toString();
    }

    private static byte[] generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    public ResponseCookie createCookie(String tokenName, String tokenValue, long tokenMaxAge) {
        return ResponseCookie.from(tokenName, tokenValue)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(tokenMaxAge + 10)
                .sameSite("Strict")
                .build();
    }

    public String getCookie(HttpServletRequest request, String cookieName) {
        String cookieValue = "";
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    cookieValue = cookie.getValue();
                }
            }
        }
        return cookieValue;
    }

    public void deleteCookie(HttpServletRequest request, HttpServletResponse response, String cookieName) {
        if (!getCookie(request, cookieName).isEmpty()) {
            response.addHeader(HttpHeaders.SET_COOKIE, createCookie(cookieName, "", -10).toString());
        }
    }

}
