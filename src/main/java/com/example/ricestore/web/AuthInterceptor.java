package com.example.ricestore.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Redirects anonymous visitors to /login for every page except login, signup and static files. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_EMAIL = "userEmail";
    public static final String USER_NAME = "userName";

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute(USER_EMAIL) != null) return true;
        res.sendRedirect(req.getContextPath() + "/login");
        return false;
    }

    @Configuration
    static class Registration implements WebMvcConfigurer {
        private final AuthInterceptor interceptor;

        Registration(AuthInterceptor interceptor) {
            this.interceptor = interceptor;
        }

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(interceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns("/login", "/signup", "/css/**", "/error");
        }
    }
}
