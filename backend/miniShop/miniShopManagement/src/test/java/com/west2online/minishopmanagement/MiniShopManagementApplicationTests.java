package com.west2online.minishopmanagement;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import javax.crypto.SecretKey;

import io.jsonwebtoken.security.SignatureException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MiniShopManagementApplicationTests {

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void contextLoads() {
    }

    /**
     * 密码加密测试
     */
    @Test
    void testPassword() {
        //BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();


        String password = "12345678";

        String password1 = encoder.encode(password);
        String password2 = encoder.encode(password);
//
//        System.out.println(password1);//case: $2a$10$UGzihP.L/2b4MULkACKWzeUqfh13vqZApPHJ/amumg6esl71KX8G.
//        System.out.println(password2);//case: $2a$10$xqVcaZR20v80Up.nGAZxdui9sFkSaR0IBZu8lpUqAhtAnPqUoHUJm
//
//        System.out.println(password1.equals(password2));//false
//
//        System.out.println(encoder.matches(password, password1));//true
//        System.out.println(encoder.matches(password, password2));//true
        assertNotEquals(password1, password2);

        assertTrue(encoder.matches(password, password1));
        assertTrue(encoder.matches(password, password2));

        assertFalse(encoder.matches("wrongPassword", password1));
    }

    /**
     * 生成和解析JWT测试
     */
    @Test
    void testJWT(){
        //利用 HS256 生成随机签名密钥
        SecretKey key = Jwts.SIG.HS256.key().build();

        //生成 JWT
        String token = Jwts.builder() //创建
                .subject("1001") //设置用户id
                .expiration(new Date(System.currentTimeMillis() + 60000)) //设置过期时间
                .signWith(key) //密钥签名
                .compact(); //生成最终令牌

        //验证并解析 JWT
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        //获取 用户 id
        String userId = claims.getSubject();

        System.out.println(userId);

        assertEquals("1001", userId);


        SecretKey key2 = Jwts.SIG.HS256.key().build();

        String token2 = Jwts.builder() //创建
                .subject("1001") //设置用户id
                .expiration(new Date(System.currentTimeMillis() - 1000)) //设置过期时间
                .signWith(key2) //密钥签名
                .compact(); //生成最终令牌

        /**
         * 密钥不匹配测试
         */
        assertThrows(SignatureException.class, () -> {
            Jwts.parser()
                    .verifyWith(key2)
                    .build()
                    .parseSignedClaims(token);
        });

        /**
         * 过期测试
         */
        assertThrows(ExpiredJwtException.class, () -> {
            Jwts.parser()
                    .verifyWith(key2)
                    .build()
                    .parseSignedClaims(token2);
        });
    }

}
