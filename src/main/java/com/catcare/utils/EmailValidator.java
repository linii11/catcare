package com.catcare.utils;

import java.util.regex.Pattern;

/**
 * 邮箱格式校验（常用子集），与前端个人中心/注册提示一致。
 */
public final class EmailValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.!#$%&'*+/=?^`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

    private EmailValidator() {}

    public static boolean isValid(String email) {
        if (email == null) return false;
        String v = email.trim();
        if (v.isEmpty()) return false;
        if (v.length() > 80) return false;
        return EMAIL_PATTERN.matcher(v).matches();
    }
}
