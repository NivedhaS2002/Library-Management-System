package com.example.library.service;

import com.example.library.domain.OtpToken;
import com.example.library.domain.User;
import com.example.library.repository.OtpRepository;
import com.example.library.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final OtpRepository otpRepo;
    private final EmailService emailService;

    public UserService(
            UserRepository userRepo,
            OtpRepository otpRepo,
            EmailService emailService
    ) {
        this.userRepo = userRepo;
        this.otpRepo = otpRepo;
        this.emailService = emailService;
    }

    /* ================= ALL USERS ================= */
    public List<User> findAllUsers() {
        return userRepo.findAll();
    }

    /* ================= LOGIN OTP ================= */
    @Transactional
    public void generateLoginOtp(String email) {

        User user = userRepo.findByEmail(email)
                .orElse(null);

        // ❌ Google users NEVER get OTP
        if (user == null || !"LOCAL".equals(user.getProvider())) {
            return;
        }

        otpRepo.deleteAllByEmail(email);

        String otp = String.valueOf(
                100000 + new Random().nextInt(900000)
        );

        OtpToken token = new OtpToken();
        token.setEmail(email);
        token.setOtp(otp);
        token.setExpiryTime(
                LocalDateTime.now().plusMinutes(5)
        );

        otpRepo.save(token);

        emailService.sendMail(
                email,
                "Login OTP",
                "Your OTP is: " + otp
        );
    }

    /* ================= VERIFY LOGIN OTP ================= */
    @Transactional
    public boolean verifyLoginOtp(String email, String otp) {

        OtpToken token = otpRepo
                .findTopByEmailOrderByExpiryTimeDesc(email)
                .orElse(null);

        if (token == null ||
            token.getExpiryTime().isBefore(LocalDateTime.now()) ||
            !token.getOtp().equals(otp)) {

            return false;
        }

        otpRepo.delete(token);
        return true;
    }

    /* ================= REGISTER OTP ================= */
    @Transactional
    public void generateOtp(String email) {

        String otp = String.valueOf(
                100000 + new Random().nextInt(900000)
        );

        OtpToken token = new OtpToken();
        token.setEmail(email);
        token.setOtp(otp);
        token.setExpiryTime(
                LocalDateTime.now().plusMinutes(5)
        );

        otpRepo.save(token);

        emailService.sendMail(
                email,
                "Registration OTP",
                "Your OTP is: " + otp
        );
    }
    public User findByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found with email: " + email));
    }
}
