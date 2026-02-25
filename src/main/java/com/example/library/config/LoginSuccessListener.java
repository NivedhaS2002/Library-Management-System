package com.example.library.config;

import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.example.library.service.OnlineUserService;

@Component
public class LoginSuccessListener
        implements ApplicationListener<AuthenticationSuccessEvent> {

    private final OnlineUserService onlineUserService;

    public LoginSuccessListener(OnlineUserService onlineUserService) {
        this.onlineUserService = onlineUserService;
    }

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event) {

        Authentication auth = event.getAuthentication();

        String email = auth.getName(); // WORKS for BOTH Google & Email login

        onlineUserService.userLoggedIn(email);
    }
}
