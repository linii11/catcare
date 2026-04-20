package com.catcare.utils;

import jakarta.servlet.http.HttpServletRequest;

public final class HttpRequestClientIp {
    private HttpRequestClientIp() {}

    public static String resolve(HttpServletRequest request) {
        if (request == null) return null;
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
