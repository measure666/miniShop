package com.west2online.minishopmanagement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@Transactional // 每个测试结束后回滚，其他测试可以重复使用相同的用户名
abstract class ApiTestSupport {

    static final String PASSWORD = "ExampleOnly123";
    static final SecretKey TEST_KEY = Jwts.SIG.HS256.key().build();

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    // 只在本次测试中使用这把密钥，无需本地的 application-dev.yml。
    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("minishop.jwt.user-secret-key", () -> Encoders.BASE64.encode(TEST_KEY.getEncoded()));
    }

    MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body)
            throws JsonProcessingException {
        return request.contentType(APPLICATION_JSON).content(objectMapper.writeValueAsBytes(body));
    }

    MockHttpServletRequestBuilder register(String username) throws JsonProcessingException {
        return json(post("/user/register"), Map.of(
                "username", username, "password", PASSWORD, "name", "测试用户",
                "phone", "13000000000", "sex", "男"));
    }

    MockHttpServletRequestBuilder login(String username, String password) throws JsonProcessingException {
        return json(post("/user/login"), Map.of("username", username, "password", password));
    }

    // MiniShop 中 HTTP 200 也可能是业务失败，所以要同时检查 code。
    ResultActions success(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1));
    }

    void expectBusinessError(MockHttpServletRequestBuilder request, String message) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value(message))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // 等同于在 Apifox 中注册、登录，然后提取 $.data.token。
    String registerAndLogin(String username) throws Exception {
        success(register(username));
        byte[] response = success(login(username, PASSWORD))
                .andExpect(jsonPath("$.data.username").value(username))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn().getResponse().getContentAsByteArray();

        JsonNode data = objectMapper.readTree(response).get("data");
        return data.get("token").asText();
    }
}
