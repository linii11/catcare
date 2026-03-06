package com.catcare.config;

import com.catcare.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("currentUser")
    public User addCurrentUser(HttpSession session) {
        if (session == null) return null;
        Object user = session.getAttribute("user");
        return user instanceof User ? (User) user : null;
    }
}
