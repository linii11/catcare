package com.catcare.utils;

import java.util.regex.Pattern;

/**
 * 手机号格式校验工具，统一全站使用。
 */
public class PhoneValidator {

    // 统一放宽为任意 11 位数字，前端文案提示为「请输入 11 位数字手机号」
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{11}$");

    public static boolean isValid(String phone) {
        if (phone == null) return false;
        String v = phone.trim();
        if (v.isEmpty()) return false;
        return PHONE_PATTERN.matcher(v).matches();
    }
}

