package com.example.library.web;

import com.example.library.service.OnlineUserService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Set;

@ControllerAdvice
public class GlobalModelAdvice {

    private final OnlineUserService onlineUserService;

    public GlobalModelAdvice(OnlineUserService onlineUserService) {
        this.onlineUserService = onlineUserService;
    }

    @ModelAttribute("onlineUsers")
    public Set<String> onlineUsers() {
        return onlineUserService.getOnlineUsers(); // ← use ACTUAL name
    }

}
