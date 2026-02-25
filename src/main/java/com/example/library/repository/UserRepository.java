package com.example.library.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.library.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ LOGIN / AUTHENTICATION (EMAIL-BASED)
    Optional<User> findByEmail(String email);

    // ✅ ONLINE USERS FEATURE
    List<User> findByEmailIn(Set<String> emails);

}
