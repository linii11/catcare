package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.security.JwtService;
import com.catcare.service.AuthService;
import com.catcare.service.LoginLogService;
import com.catcare.utils.HttpRequestClientIp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final LoginLogService loginLogService;

    public ApiAuthController(AuthService authService, UserRepository userRepository, JwtService jwtService,
                             LoginLogService loginLogService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.loginLogService = loginLogService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> body, HttpSession session,
                                                  HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");
        String attempt = username != null ? username.trim() : "";
        String ip = HttpRequestClientIp.resolve(request);
        Optional<User> userOpt = authService.login(username, password);
        if (userOpt.isEmpty()) {
            loginLogService.record(null, attempt.isEmpty() ? "-" : attempt, false, ip);
            return ApiResponse.error(4001, "用户名或密码错误");
        }
        User user = userOpt.get();
        loginLogService.record(user.getId(), user.getUsername(), true, ip);
        session.setAttribute("user", user);
        return ApiResponse.success(authPayload(user));
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username");
        String password = body.get("password");
        String confirmPassword = body.get("confirmPassword");
        String phone = body.get("phone");
        String email = body.get("email");

        if (password != null && !password.equals(confirmPassword)) {
            return ApiResponse.error(4002, "两次密码不一致");
        }
        Optional<String> err = authService.register(username, password, phone, email);
        if (err.isPresent()) {
            return ApiResponse.error(4003, err.get());
        }
        User user = userRepository.findByUsername(username.trim()).orElseThrow();
        session.setAttribute("user", user);
        return ApiResponse.success(authPayload(user));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(@ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "未登录");
        }
        User fresh = userRepository.findById(currentUser.getId()).orElse(currentUser);
        Map<String, Object> data = new HashMap<>();
        data.put("id", fresh.getId());
        data.put("username", fresh.getUsername());
        data.put("role", fresh.getRole());
        data.put("admin", fresh.isAdmin());
        data.put("avatarUrl", fresh.getAvatarUrl());
        data.put("phone", fresh.getPhone());
        data.put("email", fresh.getEmail());
        data.put("feedEnabled", fresh.isFeedEnabled());
        data.put("adoptionEnabled", fresh.isAdoptionEnabled());
        return ApiResponse.success(data);
    }

    @PostMapping("/logout")
    public ApiResponse<Map<String, Object>> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("message", "已退出登录");
        return ApiResponse.success(data);
    }

    private Map<String, Object> authPayload(User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("token", jwtService.generateToken(user));

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("username", user.getUsername());
        userData.put("role", user.getRole());
        userData.put("admin", user.isAdmin());
        userData.put("avatarUrl", user.getAvatarUrl());
        userData.put("phone", user.getPhone());
        userData.put("email", user.getEmail());
        userData.put("feedEnabled", user.isFeedEnabled());
        userData.put("adoptionEnabled", user.isAdoptionEnabled());

        data.put("user", userData);
        return data;
    }
}
