package com.west2online.minishopmanagement.common.utils;

import com.west2online.minishopmanagement.common.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 获取签名密钥
     * @return
     */
    private SecretKey getSecretKey() {
        String secretKey = jwtProperties.getUserSecretKey();

        //BASE64 解码 String -> byte
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        //构造 SecretKey 对象
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        return key;
    }

    /**
     * 生成 JWT
     * @param userId
     * @return
     */
    public String createJwt(Long userId){

        //获取签名密钥
        SecretKey key = getSecretKey();

        //将时长换为毫秒
        long ttlMillis = jwtProperties.getUserTtl().toMillis();

        long now = System.currentTimeMillis();

        Date expiration = new Date(now + ttlMillis);

        String token = Jwts.builder()
                .subject(String.valueOf(userId))//Long -> String 设置用户id
                .expiration(expiration) //设置过期时间
                .signWith(key) //密钥签名
                .compact(); //生成最终令牌

        return token;
    }

    /**
     * 校验并解析JWT令牌
     * @param token JWT令牌
     * @return 载荷数据
     */
    public Claims parseJwt(String token) {

        //获取签名密钥
        SecretKey key = getSecretKey();

        //校验并解析JWT
        Claims claims = Jwts.parser() //创建解析器构建器
                .verifyWith(key) //验签密钥
                .build() //构建解析器
                .parseSignedClaims(token) //解析令牌、验证签名并检查过期时间
                .getPayload(); //获载荷数据

        return claims;
    }
}
