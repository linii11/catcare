package com.catcare.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户登录尝试记录（成功或失败），便于安全审计与论文中「登录日志表」设计。
 */
@Entity
@Table(name = "login_log")
public class LoginLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录成功时写入；失败时为空 */
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "username_attempt", nullable = false, length = 50)
    private String usernameAttempt;

    @Column(name = "success", nullable = false)
    private boolean success;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsernameAttempt() { return usernameAttempt; }
    public void setUsernameAttempt(String usernameAttempt) { this.usernameAttempt = usernameAttempt; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
