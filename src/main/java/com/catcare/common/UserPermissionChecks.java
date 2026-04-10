package com.catcare.common;

import com.catcare.entity.User;
import com.catcare.repository.UserRepository;

import java.util.Optional;

/**
 * 用户云养互动（发帖/评论/点赞）与领养申请权限校验。
 */
public final class UserPermissionChecks {

    private UserPermissionChecks() {}

    public static Optional<String> ensureFeedInteraction(UserRepository userRepository, User sessionUser) {
        if (sessionUser == null) {
            return Optional.of("请先登录");
        }
        if (sessionUser.isAdmin()) {
            return Optional.empty();
        }
        User u = userRepository.findById(sessionUser.getId()).orElse(sessionUser);
        if (!u.isFeedEnabled()) {
            return Optional.of("您无权限操作！");
        }
        return Optional.empty();
    }

    public static Optional<String> ensureAdoption(UserRepository userRepository, User sessionUser) {
        if (sessionUser == null) {
            return Optional.of("请先登录");
        }
        if (sessionUser.isAdmin()) {
            return Optional.empty();
        }
        User u = userRepository.findById(sessionUser.getId()).orElse(sessionUser);
        if (!u.isAdoptionEnabled()) {
            return Optional.of("您无权限操作！");
        }
        return Optional.empty();
    }
}
