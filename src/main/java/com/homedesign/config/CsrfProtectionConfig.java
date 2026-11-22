package com.homedesign.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Configuration
public class CsrfProtectionConfig implements WebMvcConfigurer {
    public static final String SESSION_KEY = "_csrfToken";
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                String method = request.getMethod();
                if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) return true;
                HttpSession session = request.getSession(false);
                String expected = session == null ? null : (String) session.getAttribute(SESSION_KEY);
                String supplied = request.getParameter("_csrf");
                if (supplied == null) supplied = request.getHeader("X-CSRF-TOKEN");
                if (expected == null || supplied == null || !constantTimeEquals(expected, supplied)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your session token is missing or expired. Refresh the page and try again.");
                }
                return true;
            }
        });
    }
    public static String getOrCreateToken(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_KEY);
        if (token == null) { token = UUID.randomUUID().toString(); session.setAttribute(SESSION_KEY, token); }
        return token;
    }
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0; for (int i = 0; i < a.length(); i++) result |= a.charAt(i) ^ b.charAt(i);
        return result == 0;
    }
}
