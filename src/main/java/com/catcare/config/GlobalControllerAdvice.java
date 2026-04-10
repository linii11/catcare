package com.catcare.config;

import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public GlobalControllerAdvice(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * 禁止把请求里的参数（含与 URL 路径变量同名的 id）绑定到 currentUser，
     * 否则会改写 User 主键，触发 Hibernate：identifier was altered from 14 to 1。
     */
    @InitBinder("currentUser")
    public void initCurrentUserBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id", "password");
    }

    @ModelAttribute("currentUser")
    public User addCurrentUser(HttpSession session, HttpServletRequest request) {
        if (session != null) {
            Object user = session.getAttribute("user");
            if (user instanceof User u) return u;
        }
        String auth = request != null ? request.getHeader("Authorization") : null;
        if (auth == null || !auth.startsWith("Bearer ")) return null;
        String token = auth.substring("Bearer ".length()).trim();
        if (token.isEmpty()) return null;
        Optional<Long> userId = jwtService.parseUserId(token);
        return userId.flatMap(userRepository::findById).orElse(null);
    }
}
