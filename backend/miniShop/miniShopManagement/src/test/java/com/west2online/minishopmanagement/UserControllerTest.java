package com.west2online.minishopmanagement;

import com.west2online.minishopmanagement.common.context.BaseContext;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.server.mapper.UserMapper;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest extends ApiTestSupport {

    @MockitoSpyBean
    UserMapper userMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    @DisplayName("未登录时查询个人信息返回 401")
    void getInfoWithoutTokenReturns401() throws Exception {
        // 不传 token，拦截器应该在进入 Controller 前返回 401。
        mockMvc.perform(get("/user/info"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("未登录时不能修改资料、修改密码或退出")
    void cannotChangeAccountOrLogoutWithoutToken() throws Exception {
        mockMvc.perform(put("/user/info")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/user/password")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/user/logout")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("注册后只保存密码哈希，重复注册失败")
    void registerStoresPasswordHashAndRejectsDuplicate() throws Exception {
        success(register("alice"));
        User saved = userMapper.getByUsername("alice");
        assertNotNull(saved);
        assertNotEquals(PASSWORD, saved.getPassword());
        assertTrue(passwordEncoder.matches(PASSWORD, saved.getPassword()));

        expectBusinessError(register("alice"), "该用户名已存在");
        assertEquals(1, jdbc.queryForObject("select count(*) from user", Integer.class));
    }

    @DisplayName("空白、过短或过长的用户名不能注册")
    @ParameterizedTest
    @ValueSource(strings = {"    ", "abc", "123456789012345678901234567890123"})
    void invalidUsernameDoesNotCreateUser(String username) throws Exception {
        mockMvc.perform(register(username))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").isNotEmpty());

        assertNull(userMapper.getByUsername(username));
    }

    @Test
    @DisplayName("数据库拒绝重复用户名时返回 409，保留原账号")
    void databaseUniqueConstraintFailureReturns409AndKeepsOriginalUser() throws Exception {
        success(register("alice"));
        User original = userMapper.getByUsername("alice");

        // 模拟并发注册时查重未命中。只替换这一次查询，INSERT 仍会触发真实的唯一约束。
        doReturn(null).when(userMapper).getByUsername("alice");
        mockMvc.perform(register("alice"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("数据已存在，请勿重复添加"));

        assertEquals(1, jdbc.queryForObject("select count(*) from user", Integer.class));
        assertEquals(original.getPassword(), userMapper.getById(original.getId()).getPassword());
    }

    @Test
    @DisplayName("密码错误和用户不存在时都拒绝登录")
    void loginRejectsWrongPasswordAndUnknownUsername() throws Exception {
        success(register("alice"));
        expectBusinessError(login("alice", "incorrect123"), "用户名或密码错误");
        expectBusinessError(login("unknown", PASSWORD), "用户名或密码错误");
    }

    @Test
    @DisplayName("传入他人 ID 时仍只能查询和修改自己的资料")
    void canReadAndUpdateOnlyOwnProfile() throws Exception {
        String alice = registerAndLogin("alice");
        String bob = registerAndLogin("bobby");
        Long aliceId = userMapper.getByUsername("alice").getId();

        // 即使请求里带了其他人的 id，也只能按当前 token 对应的身份读写。
        success(get("/user/info").header("token", bob).param("id", aliceId.toString()))
                .andExpect(jsonPath("$.data.username").value("bobby"))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath());
        success(json(put("/user/info").header("token", bob), Map.of(
                "id", aliceId, "name", "小李", "sex", "女", "phone", "13000000001")));

        success(get("/user/info").header("token", bob))
                .andExpect(jsonPath("$.data.name").value("小李"))
                .andExpect(jsonPath("$.data.phone").value("13000000001"))
                .andExpect(jsonPath("$.data.sex").value("女"));
        success(get("/user/info").header("token", alice))
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.name").value("测试用户"))
                .andExpect(jsonPath("$.data.phone").value("13000000000"));
        assertNull(BaseContext.getCurrentId(), "请求结束后应清理当前用户 ID");
    }

    @Test
    @DisplayName("手机号不合法时保留原资料")
    void invalidProfileLeavesExistingInfoUnchanged() throws Exception {
        String token = registerAndLogin("alice");
        mockMvc.perform(json(put("/user/info").header("token", token), Map.of(
                        "name", "小王", "sex", "女", "phone", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(0));
        success(get("/user/info").header("token", token))
                .andExpect(jsonPath("$.data.phone").value("13000000000"));
    }

    @Test
    @DisplayName("修改密码要验证原密码，修改成功后只能用新密码登录")
    void changePasswordRequiresOldPasswordAndChangesLogin() throws Exception {
        String token = registerAndLogin("alice");
        String newPassword = "AnotherExample456";
        expectBusinessError(json(put("/user/password").header("token", token),
                Map.of("oldPassword", "incorrect123", "newPassword", newPassword)), "原密码不匹配");
        success(login("alice", PASSWORD));

        success(json(put("/user/password").header("token", token),
                Map.of("oldPassword", PASSWORD, "newPassword", newPassword)));
        expectBusinessError(login("alice", PASSWORD), "用户名或密码错误");
        success(login("alice", newPassword)).andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    @DisplayName("过期的 Token 不能查询个人信息或待办")
    void expiredTokenCannotReadProfileOrTodos() throws Exception {
        success(register("alice"));
        Long userId = userMapper.getByUsername("alice").getId();
        // 用相同的测试密钥签名，过期时间设为一分钟前，无需等待真实的过期时间。
        String expiredToken = Jwts.builder()
                .subject(userId.toString())
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(TEST_KEY)
                .compact();

        mockMvc.perform(get("/user/info").header("token", expiredToken))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/todo/page").header("token", expiredToken)
                        .param("page", "1").param("pageSize", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("退出成功后，客户端不带 Token 时访问被拒绝")
    void logoutReturnsSuccessAndClientWithoutTokenIsRejected() throws Exception {
        String token = registerAndLogin("alice");
        success(post("/user/logout").header("token", token));
        mockMvc.perform(get("/user/info")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("退出后继续使用旧 Token 应返回 401")
    void oldTokenShouldBeRejectedAfterLogout() throws Exception {
        String token = registerAndLogin("alice");
        success(get("/user/info").header("token", token));
        success(post("/user/logout").header("token", token));

        // 保留旧 token。assertAll 确保第一个检查失败时，第二个检查仍然执行。
        assertAll(
                () -> mockMvc.perform(get("/user/info").header("token", token))
                        .andExpect(status().isUnauthorized()),
                () -> mockMvc.perform(get("/todo/page").header("token", token)
                                .param("page", "1").param("pageSize", "10"))
                        .andExpect(status().isUnauthorized())
        );
    }
}
