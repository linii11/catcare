package com.catcare.controller;

import com.catcare.entity.User;
import com.catcare.service.AuthService;
import com.catcare.service.LoginLogService;
import com.catcare.utils.HttpRequestClientIp;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private static final String REMEMBER_USERNAME_COOKIE = "remembered_username";
    private static final int REMEMBER_DAYS = 7;

    private final AuthService authService;
    private final LoginLogService loginLogService;

    public AuthController(AuthService authService, LoginLogService loginLogService) {
        this.authService = authService;
        this.loginLogService = loginLogService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String from,
                            jakarta.servlet.http.HttpServletRequest request,
                            Model model) {
        model.addAttribute("from", from != null ? from : "");
        String fromCookie = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (REMEMBER_USERNAME_COOKIE.equals(c.getName())) {
                    fromCookie = c.getValue();
                    break;
                }
            }
        }
        model.addAttribute("rememberedUsername", fromCookie != null ? fromCookie : "");
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(required = false) String from,
                        @RequestParam(required = false) String remember,
                        HttpSession session,
                        HttpServletRequest request,
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        String ip = HttpRequestClientIp.resolve(request);
        Optional<User> userOpt = authService.login(username, password);
        if (userOpt.isEmpty()) {
            loginLogService.record(null, username, false, ip);
            redirectAttributes.addFlashAttribute("error", "用户名或密码错误");
            redirectAttributes.addAttribute("from", from != null ? from : "");
            return "redirect:/login";
        }
        User user = userOpt.get();
        loginLogService.record(user.getId(), user.getUsername(), true, ip);
        session.setAttribute("user", user);
        Cookie cookie = new Cookie(REMEMBER_USERNAME_COOKIE, username.trim());
        cookie.setPath("/");
        if ("1".equals(remember) || "on".equals(remember) || "true".equals(remember)) {
            cookie.setMaxAge(REMEMBER_DAYS * 24 * 60 * 60);
        } else {
            cookie.setMaxAge(0);
        }
        response.addCookie(cookie);
        String path = (from != null && !from.isBlank()) ? from.trim() : "";
        if (!path.isEmpty()) {
            if (!path.startsWith("/")) path = "/" + path;
            if (path.contains("//") || path.contains("%2f") || path.toLowerCase().startsWith("http")) path = "";
        }
        if (path.isEmpty() && user.isAdmin()) {
            path = "/admin";
        }
        return !path.isEmpty() ? "redirect:" + path : "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String confirmPassword,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String email,
                           RedirectAttributes redirectAttributes) {
        if (password != null && !password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "两次密码不一致");
            redirectAttributes.addFlashAttribute("username", username);
            redirectAttributes.addFlashAttribute("phone", phone);
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/register";
        }
        Optional<String> err = authService.register(username, password, phone, email);
        if (err.isPresent()) {
            redirectAttributes.addFlashAttribute("error", err.get());
            redirectAttributes.addFlashAttribute("username", username);
            redirectAttributes.addFlashAttribute("phone", phone);
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/register";
        }
        redirectAttributes.addFlashAttribute("success", "注册成功，请登录");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
