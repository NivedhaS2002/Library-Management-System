package com.example.library.web;

import com.example.library.domain.User;
import com.example.library.repository.UserRepository;
import com.example.library.service.CustomUserDetailsService;
import com.example.library.service.OnlineUserService;
import com.example.library.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService customUserDetailsService;
    private final OnlineUserService onlineUserService;

    public AuthController(
            OnlineUserService onlineUserService,
            UserService userService,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CustomUserDetailsService customUserDetailsService
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.customUserDetailsService = customUserDetailsService;
        this.onlineUserService = onlineUserService;
    }

    /* ================= LOGIN PAGE ================= */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            @RequestParam(required = false) String expired,
            Model model
    ) {

        if (error != null) {
            model.addAttribute("error", "Invalid email or password");
        }
        if (logout != null) {
            model.addAttribute("success", "You have been logged out successfully");
        }
        if (expired != null) {
            model.addAttribute("info", "Your session has expired. Please login again");
        }

        return "login";
    }

    /* ================= MANUAL LOGIN (OTP START) ================= */
    @PostMapping("/login")
    public String loginSubmit(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {

        User user = userRepository.findByEmail(username)
                .orElse(null);

        if (user == null ||
            !passwordEncoder.matches(password, user.getPassword()) ||
            !"LOCAL".equals(user.getProvider())) {

            model.addAttribute("error", "Invalid email or password");
            return "login";
        }

        userService.generateLoginOtp(username);

        session.setAttribute("LOGIN_EMAIL", username);
        session.setAttribute("OTP_MSG", "OTP has been sent to your email");

        return "redirect:/login-otp";
    }

    /* ================= LOGIN OTP PAGE ================= */
    @GetMapping("/login-otp")
    public String loginOtpPage(HttpSession session, Model model) {

        String msg = (String) session.getAttribute("OTP_MSG");
        if (msg != null) {
            model.addAttribute("info", msg);
            session.removeAttribute("OTP_MSG");
        }

        return "login-otp";
    }

    /* ================= VERIFY LOGIN OTP ================= */
    @PostMapping("/login-otp")
    public String verifyLoginOtp(
            @RequestParam String otp,
            HttpSession session,
            Model model
    ) {

        String email = (String) session.getAttribute("LOGIN_EMAIL");

        if (email == null || !userService.verifyLoginOtp(email, otp)) {
            model.addAttribute("error", true);
            return "login-otp";
        }

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(email);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        // ✅ mark online
        onlineUserService.userLoggedIn(email);

        session.removeAttribute("LOGIN_EMAIL");

        return "redirect:/books";
    }

    /* ================= REGISTER ================= */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {

        if (userRepository.findByEmail(email).isPresent()) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");
        user.setProvider("LOCAL");
        user.setEnabled(false); // OTP pending

        userRepository.save(user);

        userService.generateOtp(email);

        session.setAttribute("REGISTER_EMAIL", email);
        session.setAttribute("OTP_MSG", "OTP has been sent to your email");

        return "redirect:/verify-otp";
    }

    /* ================= REGISTER OTP PAGE ================= */
    @GetMapping("/verify-otp")
    public String registerOtpPage(HttpSession session, Model model) {

        String msg = (String) session.getAttribute("OTP_MSG");
        if (msg != null) {
            model.addAttribute("info", msg);
            session.removeAttribute("OTP_MSG");
        }

        return "verify-otp";
    }
}
