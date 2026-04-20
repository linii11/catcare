package com.catcare.config;

import com.catcare.entity.SystemConfig;
import com.catcare.entity.User;
import com.catcare.repository.SystemConfigRepository;
import com.catcare.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 初始化默认数据：管理员账号 admin、ADMIN，密码均为 123456。
 * <p>
 * 若库中已存在同名用户（例如早期测试写入的明文密码或其它哈希），原先逻辑会跳过创建，
 * 导致无法用 123456 登录。此处对已存在的管理员账号会校验密码：与 123456 不一致时重新写入 BCrypt 哈希。
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initAdminUser(UserRepository userRepository,
                                           PasswordEncoder passwordEncoder) {
        return args -> {
            ensureAdmin(userRepository, passwordEncoder, "admin");
            ensureAdmin(userRepository, passwordEncoder, "ADMIN");
        };
    }

    @Bean
    public CommandLineRunner initSystemConfig(SystemConfigRepository systemConfigRepository) {
        return args -> {
            if (systemConfigRepository.findByConfigKey("platform.name").isEmpty()) {
                SystemConfig c = new SystemConfig();
                c.setConfigKey("platform.name");
                c.setConfigValue("校园流浪猫云养护平台");
                c.setRemark("前台展示用平台名称，可在库中修改");
                c.setUpdatedAt(LocalDateTime.now());
                systemConfigRepository.save(c);
            }
        };
    }

    private void ensureAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder, String username) {
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) {
            User admin = new User();
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole("ADMIN");
            admin.setPhone(null);
            admin.setEmail(null);
            admin.setCreatedAt(java.time.LocalDateTime.now());
            userRepository.save(admin);
            return;
        }
        User u = opt.get();
        boolean needSave = false;
        if (!"ADMIN".equalsIgnoreCase(u.getRole())) {
            u.setRole("ADMIN");
            needSave = true;
        }
        if (!passwordEncoder.matches("123456", u.getPassword())) {
            u.setPassword(passwordEncoder.encode("123456"));
            needSave = true;
        }
        if (needSave) {
            userRepository.save(u);
        }
    }
}

