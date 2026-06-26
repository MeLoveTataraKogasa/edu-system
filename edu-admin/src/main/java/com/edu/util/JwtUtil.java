package com.edu.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * JWT工具类
 * 负责生成和解析JWT令牌
 */
@Component
public class JwtUtil {
    
    /**
     * JWT签名密钥（从配置文件读取）
     */
    @Value("${jwt.secret}")
    private String secret;
    
    /**
     * JWT过期时间（毫秒，从配置文件读取）
     */
    @Value("${jwt.expire}")
    private long expire;

    /**
     * 生成JWT令牌
     * @param userId 用户ID
     * @param role 用户角色
     * @return JWT令牌字符串
     */
    public String generateToken(Long userId, String role) {
        Date now = new Date();
        Date expireTime = new Date(now.getTime() + expire);
        
        return Jwts.builder()
                // 设置主题（用户ID）
                .setSubject(userId.toString())
                // 设置自定义声明（用户角色）
                .claim("role", role)
                // 设置签发时间
                .setIssuedAt(now)
                // 设置过期时间
                .setExpiration(expireTime)
                // 使用HS256算法签名
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    /**
     * 解析JWT令牌
     * @param token JWT令牌字符串
     * @return Claims对象，包含令牌中的所有声明
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }
}