package com.catcare.service;

import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.utils.EmailValidator;
import com.catcare.utils.PhoneValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        if (phoneTrim != null && phoneTrim.isEmpty()) {
            phoneTrim = null;
        }
        String emailTrim = email != null ? email.trim() : "";
        if (!emailTrim.isEmpty() && !EmailValidator.isValid(emailTrim)) {
            return Optional.of("邮箱格式不正确，请输入有效邮箱地址");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(passwordEncoder.encode(password));
        u.setRole("USER");
        u.setPhone(phoneTrim);
        u.setEmail(emailTrim.isEmpty() ? null : emailTrim);
        u.setCreatedAt(LocalDateTime.now());
        // 库里显式写入 true，便于在 Navicat/phpMyAdmin 中看到非空；语义与 null（默认允许）一致
        u.setFeedEnabled(Boolean.TRUE);
        u.setAdoptionEnabled(Boolean.TRUE);
        userRepository.save(u);
        return Optional.empty();
    }

    /**
     * 更新手机号、邮箱；可选同时修改密码（填写新密码时须校验当前密码）。
     */
    @Transactional
    public Optional<String> updateProfile(Long userId, String phone, String email,
                                          String currentPassword, String newPassword, String confirmPassword) {
        Optional<User> opt = userRepository.findById(userId);
        if (opt.isEmpty()) return Optional.of("用户不存在");
        User u = opt.get();

        String phoneTrim = phone != null ? phone.trim() : "";
        if (phoneTrim.isEmpty()) {
            u.setPhone(null);
        } else {
            if (!PhoneValidator.isValid(phoneTrim)) {
                return Optional.of("手机号须为 11 位数字");
            }
            u.setPhone(phoneTrim);
        }

        String emailTrim = email != null ? email.trim() : "";
        if (emailTrim.isEmpty()) {
            u.setEmail(null);
        } else {
            if (!EmailValidator.isValid(emailTrim)) {
                return Optional.of("邮箱格式不正确，请输入有效邮箱地址");
            }
            u.setEmail(emailTrim);
        }

        String np = newPassword != null ? newPassword.trim() : "";
        if (!np.isEmpty()) {
            String cp = confirmPassword != null ? confirmPassword.trim() : "";
            if (!np.equals(cp)) return Optional.of("两次新密码不一致");
            if (np.length() < 6) return Optional.of("新密码至少 6 位");
            String cur = currentPassword != null ? currentPassword : "";
            if (cur.isEmpty()) return Optional.of("修改密码需填写当前密码");
            if (!passwordEncoder.matches(cur, u.getPassword())) return Optional.of("当前密码错误");
            u.setPassword(passwordEncoder.encode(np));
        }

        userRepository.save(u);
        return Optional.empty();
    }
}
