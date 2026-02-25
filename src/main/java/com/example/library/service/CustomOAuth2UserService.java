package com.example.library.service;

import com.example.library.domain.User;
import com.example.library.repository.UserRepository;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final OnlineUserService onlineUserService;

    public CustomOAuth2UserService(UserRepository userRepository,
                                   OnlineUserService onlineUserService) {
        this.userRepository = userRepository;
        this.onlineUserService = onlineUserService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {

        OAuth2User oauthUser = super.loadUser(request);

        String email = oauthUser.getAttribute("email");

        if (email == null) {
            throw new RuntimeException("Email not found from OAuth provider");
        }

        // ✅ FIXED: Optional handling
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setName(oauthUser.getAttribute("name"));
                    newUser.setRole("ROLE_USER");
                    newUser.setEnabled(true);
                    newUser.setProvider("GOOGLE");
                    return userRepository.save(newUser);
                });

        // ✅ Mark user as online
        onlineUserService.isOnline(email);

        return oauthUser;
    }
}
