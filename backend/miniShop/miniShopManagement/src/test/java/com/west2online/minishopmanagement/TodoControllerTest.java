package com.west2online.minishopmanagement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TodoControllerTest extends ApiTestSupport {

    @Test
    @DisplayName("未登录时分页查询待办返回 401")
    void pageWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/todo/page")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("未登录时不能查看、新增、修改或删除待办")
    void cannotReadOrWriteTodosWithoutToken() throws Exception {
        mockMvc.perform(get("/todo/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/todo")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/todo")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/todo/status/1").param("id", "1")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/todo").param("id", "1")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("新增、查询、修改、切换状态和删除待办")
    void createReadUpdateAndDeleteTodo() throws Exception {
        String token = registerAndLogin("alice");
        long id = addTodo(token, "复习 Java", "阅读笔记");

        success(get("/todo/{id}", id).header("token", token))
                .andExpect(jsonPath("$.data.title").value("复习 Java"))
                .andExpect(jsonPath("$.data.content").value("阅读笔记"))
                .andExpect(jsonPath("$.data.status").value(0))
                .andExpect(jsonPath("$.data.createTime").isNotEmpty())
                .andExpect(jsonPath("$.data.updateTime").isNotEmpty());

        success(json(put("/todo").header("token", token),
                Map.of("id", id, "title", "练习 Java", "content", "完成作业")));
        success(changeStatus(token, id, 1));
        success(get("/todo/{id}", id).header("token", token))
                .andExpect(jsonPath("$.data.title").value("练习 Java"))
                .andExpect(jsonPath("$.data.content").value("完成作业"))
                .andExpect(jsonPath("$.data.status").value(1));

        success(changeStatus(token, id, 0));
        success(get("/todo/{id}", id).header("token", token))
                .andExpect(jsonPath("$.data.status").value(0));

        success(delete("/todo").param("id", String.valueOf(id)).header("token", token));
        expectBusinessError(get("/todo/{id}", id).header("token", token), "待办不存在");
        success(page(token)).andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @DisplayName("分页大小及标题和内容的组合筛选生效")
    void pageCanLimitSizeAndFilterByTitleAndContent() throws Exception {
        String token = registerAndLogin("alice");
        addTodo(token, "数学作业", "完成第一章");
        addTodo(token, "英语作业", "完成第二章");
        addTodo(token, "英语阅读", "完成第一章");

        success(get("/todo/page").header("token", token).param("page", "1").param("pageSize", "1"))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.records.length()").value(1));
        success(page(token).param("title", "作业").param("content", "第一章"))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("数学作业"));
    }

    @Test
    @DisplayName("标题为空白时不新增待办")
    void blankTitleDoesNotCreateTodo() throws Exception {
        String token = registerAndLogin("alice");
        mockMvc.perform(json(post("/todo").header("token", token), Map.of("title", "  ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("标题不能为空"));
        success(page(token)).andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @DisplayName("标题或状态不合法时保留原待办")
    void invalidChangesLeaveTodoUnchanged() throws Exception {
        String token = registerAndLogin("alice");
        long id = addTodo(token, "准备考试", "复习笔记");
        mockMvc.perform(json(put("/todo").header("token", token), Map.of("id", id, "title", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(0));
        expectBusinessError(changeStatus(token, id, 2), "待办状态不合法");

        success(get("/todo/{id}", id).header("token", token))
                .andExpect(jsonPath("$.data.title").value("准备考试"))
                .andExpect(jsonPath("$.data.status").value(0));
    }

    @Test
    @DisplayName("修改或删除不存在的待办返回业务失败")
    void cannotUpdateOrDeleteMissingTodo() throws Exception {
        String token = registerAndLogin("alice");
        // 此时测试库里没有待办。
        expectBusinessError(json(put("/todo").header("token", token),
                Map.of("id", 999, "title", "不存在")), "待办更新失败");
        expectBusinessError(changeStatus(token, 999, 1), "待办更新失败");
        expectBusinessError(delete("/todo").param("id", "999").header("token", token), "待办删除失败");
    }

    @Test
    @DisplayName("其他用户无法查询、修改或删除我的待办")
    void otherUserCannotSeeChangeOrDeleteOwnersTodo() throws Exception {
        String alice = registerAndLogin("alice");
        long id = addTodo(alice, "个人计划", "原始内容");
        byte[] response = success(get("/user/info").header("token", alice))
                .andReturn().getResponse().getContentAsByteArray();
        String aliceId = objectMapper.readTree(response).at("/data/id").asText();

        String bob = registerAndLogin("bobby");
        addTodo(bob, "自己的计划", "练习编程");
        // 请求中的 userId 不能替代服务端从 token 解析出的身份。
        success(page(bob).param("userId", aliceId))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("自己的计划"));
        expectBusinessError(get("/todo/{id}", id).header("token", bob), "待办不存在");
        expectBusinessError(json(put("/todo").header("token", bob),
                Map.of("id", id, "title", "改过的标题", "content", "改过的内容")), "待办更新失败");
        expectBusinessError(changeStatus(bob, id, 1), "待办更新失败");
        expectBusinessError(delete("/todo").param("id", String.valueOf(id)).header("token", bob),
                "待办删除失败");

        // 最后换回原用户，检查数据确实保留，且没有被修改。
        success(get("/todo/{id}", id).header("token", alice))
                .andExpect(jsonPath("$.data.title").value("个人计划"))
                .andExpect(jsonPath("$.data.content").value("原始内容"))
                .andExpect(jsonPath("$.data.status").value(0));
    }

    private MockHttpServletRequestBuilder page(String token) {
        return get("/todo/page").header("token", token).param("page", "1").param("pageSize", "10");
    }

    private MockHttpServletRequestBuilder changeStatus(String token, long id, int status) {
        return put("/todo/status/{status}", status).param("id", String.valueOf(id)).header("token", token);
    }

    private long addTodo(String token, String title, String content) throws Exception {
        success(json(post("/todo").header("token", token), Map.of("title", title, "content", content)));
        // 新增接口没有返回 id。按本次测试中唯一的标题查询，避免依赖自增主键的起始值。
        byte[] response = success(page(token).param("title", title))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").isNumber())
                .andReturn().getResponse().getContentAsByteArray();
        return objectMapper.readTree(response).at("/data/records/0/id").asLong();
    }
}
