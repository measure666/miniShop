package com.west2online.minishopmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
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

}
