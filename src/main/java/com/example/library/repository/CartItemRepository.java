package com.example.library.repository;

import com.example.library.domain.BookRecord;
import com.example.library.domain.CartItem;
import com.example.library.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByUserAndBook(User user, BookRecord book);

    List<CartItem> findByUser(User user);

    void deleteByUserAndBook_BookId(User user, Long bookId);
    void deleteByUser(User user);
}

