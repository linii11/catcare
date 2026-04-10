package com.catcare.repository;

import com.catcare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    /** 历史数据曾写入「普通用户」等中文角色，统一为 USER（管理员行不受影响） */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.role = 'USER' WHERE u.role IN ('普通用户', '用户')")
    int normalizeLegacyUserRolesToUser();
}
