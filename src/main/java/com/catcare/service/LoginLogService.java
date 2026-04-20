package com.catcare.service;

import com.catcare.entity.LoginLog;
import com.catcare.repository.LoginLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LoginLogService {

    private final LoginLogRepository loginLogRepository;

    public LoginLogService(LoginLogRepository loginLogRepository) {
        this.loginLogRepository = loginLogRepository;
    }

    public void record(Long userId, String usernameAttempt, boolean success, String ip) {
        String attempt = usernameAttempt != null ? usernameAttempt.trim() : "";
        if (attempt.isEmpty()) {
            attempt = "-";
        }
        if (attempt.length() > 50) {
            attempt = attempt.substring(0, 50);
        }
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setUsernameAttempt(attempt);
        log.setSuccess(success);
        log.setIpAddress(ip);
        log.setCreatedAt(LocalDateTime.now());
        loginLogRepository.save(log);
    }
}
