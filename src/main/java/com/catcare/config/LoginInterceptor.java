package com.catcare.config;

import com.catcare.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login?from=" + request.getRequestURI());
            return false;
        }
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin") && !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }
        return true;
    }
}
