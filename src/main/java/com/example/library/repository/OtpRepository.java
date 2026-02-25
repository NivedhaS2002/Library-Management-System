package com.example.library.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.library.domain.OtpToken;

public interface OtpRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findTopByEmailOrderByExpiryTimeDesc(String email);

    void deleteAllByEmail(String email);
}
