package com.catcare.service;

import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.utils.PhoneValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> login(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        return userRepository.findByUsername(username.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()));
    }

    public Optional<String> register(String username, String password, String phone, String email) {
        if (username == null || username.trim().isEmpty()) return Optional.of("用户名为空");
        if (password == null || password.length() < 6) return Optional.of("密码至少6位");
        if (userRepository.existsByUsername(username.trim())) return Optional.of("用户名已存在");
        String phoneTrim = phone != null ? phone.trim() : null;
        if (phoneTrim != null && !phoneTrim.isEmpty() && !PhoneValidator.isValid(phoneTrim)) {
            return Optional.of("联系电话格式不正确，请输入 11 位数字手机号");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(passwordEncoder.encode(password));
        u.setRole("USER");
        u.setPhone(phoneTrim);
        u.setEmail(email != null ? email.trim() : null);
        u.setCreatedAt(LocalDateTime.now());
        userRepository.save(u);
        return Optional.empty();
    }
}
