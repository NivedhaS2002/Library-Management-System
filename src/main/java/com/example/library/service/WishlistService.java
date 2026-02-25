package com.example.library.service;

import com.example.library.domain.*;
import com.example.library.repository.WishlistRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    public WishlistService(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }
    @Transactional
    public void add(User user, BookRecord book) {
        if (user == null || book == null) return;

        boolean exists =
            wishlistRepository.existsByUserAndBook(user, book);

        if (!exists) {
            Wishlist wishlist = new Wishlist();
            wishlist.setUser(user);
            wishlist.setBook(book);
            wishlistRepository.save(wishlist);
        }
    }
    @Transactional
    public List<Wishlist> getUserWishlist(User user) {
        if (user == null) return Collections.emptyList();
        return wishlistRepository.findByUser(user);
    }
    @Transactional
    public void remove(User user, Long bookId) {
        wishlistRepository.deleteByUserAndBook_BookId(user, bookId);
    }
}


