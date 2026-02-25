package com.example.library.repository;

import com.example.library.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByUser(User user);

    boolean existsByUserAndBook(User user, BookRecord book);
    void deleteByUserAndBook_BookId(User user, Long bookId);
}
