package com.west2online.minishopmanagement.server.interceptor;

import com.west2online.minishopmanagement.common.context.BaseContext;
import com.west2online.minishopmanagement.common.properties.JwtProperties;
import com.west2online.minishopmanagement.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtTokenUserInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(jwtProperties.getUserTokenName());

        if (!StringUtils.hasText(token)){
            response.setStatus(401);
            return false;
        }

        //校验令牌
        try{
            Claims claims = jwtUtil.parseJwt(token);
            if (claims.getExpiration() == null) {
                response.setStatus(401);
                return false;
            }
            Long userId = Long.valueOf(claims.getSubject());
            BaseContext.setCurrentId(userId);
            return true;
        }catch (JwtException | IllegalArgumentException ex){
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        BaseContext.removeCurrentId();
    }
}
