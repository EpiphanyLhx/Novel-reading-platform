package com.qidian.common.utils;

import com.qidian.common.constant.AuthConstant;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtils {
    private static final String SECRET = "qidian-novel-platform-jwt-secret-key-2024";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    public static String createToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .claim(AuthConstant.USER_ID_KEY, userId)
                .claim(AuthConstant.USERNAME_KEY, username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + AuthConstant.TOKEN_EXPIRE_MS))
                .signWith(KEY)
                .compact();
    }

    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static Long getUserId(String token) {
        return parseToken(token).get(AuthConstant.USER_ID_KEY, Long.class);
    }

    public static String getUsername(String token) {
        return parseToken(token).get(AuthConstant.USERNAME_KEY, String.class);
    }
}
