package com.itheima.utils;

import io.jsonwebtoken.Jwts;
import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtils {
    // 每次启动时生成一次密钥，重启项目后需要重新登录
    private static final SecretKey KEY = Jwts.SIG.HS256.key().build();
    private static final long EXPIRE = 12 * 60 * 60 * 1000L;

    public static String generateJwt(Integer userId) {
        return Jwts.builder()
                .claim("id", userId)
                .expiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(KEY)
                .compact();
    }

    public static Integer parseUserId(String token) {
        return Jwts.parser().verifyWith(KEY).build()
                .parseSignedClaims(token).getPayload().get("id", Integer.class);
    }
}
