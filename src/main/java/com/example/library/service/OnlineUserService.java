package com.example.library.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.example.library.domain.User;
import com.example.library.repository.UserRepository;

@Service
public class OnlineUserService {

    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();
    private final UserRepository userRepository;

    public OnlineUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void userLoggedIn(String email) {
        onlineUsers.add(email);
    }

    public void userLoggedOut(String email) {
        onlineUsers.remove(email);
    }

    public boolean isOnline(String email) {
        return onlineUsers.contains(email);
    }

    // 🔥 EXISTING (keep it)
    public Set<String> getOnlineUsers() {
        return onlineUsers;
    }

    // ✅ NEW METHOD (THIS IS THE KEY)
    public List<User> getOnlineUserDetails() {
        return userRepository.findByEmailIn(onlineUsers);
    }
}
