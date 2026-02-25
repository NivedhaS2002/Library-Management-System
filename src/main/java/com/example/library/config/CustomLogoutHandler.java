package com.example.library.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.library.service.OnlineUserService;

import java.io.IOException;

@Component
public class CustomLogoutHandler implements LogoutSuccessHandler {

    private final OnlineUserService onlineUserService;

    public CustomLogoutHandler(OnlineUserService onlineUserService) {
        this.onlineUserService = onlineUserService;
    }

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        if (authentication != null) {
            onlineUserService.userLoggedOut(authentication.getName());
        }

        response.sendRedirect("/login?logout");
    }
}
