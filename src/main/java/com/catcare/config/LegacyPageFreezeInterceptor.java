package com.catcare.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 前后端分离收口阶段：冻结旧模板路由，统一跳转到前端站点。
 */
@Component
public class LegacyPageFreezeInterceptor implements HandlerInterceptor {

    @Value("${app.separated-mode:true}")
    private boolean separatedMode;

    @Value("${app.frontend-url:http://127.0.0.1:5173}")
    private String frontendUrl;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!separatedMode) {
            return true;
        }
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String target = frontendUrl + uri + (query != null && !query.isBlank() ? "?" + query : "");
        response.sendRedirect(target);
        return false;
    }
}
