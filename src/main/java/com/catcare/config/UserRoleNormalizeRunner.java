package com.catcare.config;

import com.catcare.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 启动时将历史库中的中文非管理员角色统一为 USER，与实体默认值一致。
 */
@Component
@Order(100)
public class UserRoleNormalizeRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserRoleNormalizeRunner.class);

    private final UserRepository userRepository;

    public UserRoleNormalizeRunner(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        int n = userRepository.normalizeLegacyUserRolesToUser();
        if (n > 0) {
            log.info("已将 {} 条用户的 role 从「普通用户」等统一为 USER", n);
        }
    }
}
