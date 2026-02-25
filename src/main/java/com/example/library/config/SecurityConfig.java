package com.example.library.config;

import com.example.library.service.CustomOidcUserService;
import com.example.library.config.CustomLogoutHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomOidcUserService customOidcUserService;
    private final CustomLogoutHandler customLogoutHandler;

    public SecurityConfig(
            CustomOidcUserService customOidcUserService,
            CustomLogoutHandler customLogoutHandler
    ) {
        this.customOidcUserService = customOidcUserService;
        this.customLogoutHandler = customLogoutHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                /* ================= PUBLIC ================= */
                .requestMatchers(
                    "/",
                    "/books",
                    "/books/**",
                    "/login",
                    "/login-otp",
                    "/register",
                    "/verify-otp",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**"
                ).permitAll()

                /* ================= USER ONLY (ACTIONS) ================= */
                .requestMatchers(
                    "/wishlist/**",
                    "/cart/**",
                    "/orders/**",
                    "/checkout"
                ).hasRole("USER")

                /* ================= AUTHOR ================= */
                .requestMatchers("/author/**").hasRole("AUTHOR")

                /* ================= ADMIN ================= */
                .requestMatchers("/admin/**").hasRole("ADMIN")

                /* ================= EVERYTHING ELSE ================= */
                .anyRequest().authenticated()
            )

            /* Disable default form login */
            .formLogin(form -> form.disable())

            /* OAuth2 Login */
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .userInfoEndpoint(userInfo ->
                    userInfo.oidcUserService(customOidcUserService)
                )
                .defaultSuccessUrl("/books", true)
            )

            /* Logout */
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .logoutSuccessHandler(customLogoutHandler)
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )

            /* Access Denied */
            .exceptionHandling(exception ->
                exception.accessDeniedPage("/403")
            )

            /* Session */
            .sessionManagement(session -> session
                .invalidSessionUrl("/login?expired")
                .maximumSessions(20)
                .sessionRegistry(sessionRegistry())
            );

        return http.build();
    }
}