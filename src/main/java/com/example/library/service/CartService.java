package com.example.library.service;

import com.example.library.domain.BookRecord;
import com.example.library.domain.CartItem;
import com.example.library.domain.User;
import com.example.library.repository.CartItemRepository;
import com.example.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartRepo;
    private final UserRepository userRepo;

    public CartService(CartItemRepository cartRepo, UserRepository userRepo) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
    }

    // ✅ ADD TO CART (already working)
    public void add(User user, BookRecord book) {

        CartItem item = cartRepo
            .findByUser(user)
            .stream()
            .filter(ci -> ci.getBook().getBookId().equals(book.getBookId()))
            .findFirst()
            .orElseGet(() -> {
                CartItem ci = new CartItem();
                ci.setUser(user);
                ci.setBook(book);
                ci.setQuantity(0);
                return ci;
            });

        item.setQuantity(item.getQuantity() + 1);
        cartRepo.save(item);
    }

    // ✅ USED BY CART PAGE
    public List<CartItem> getUserCart(User user) {
        return cartRepo.findByUser(user);
    }

    // ✅ USED BY CHECKOUT
    public List<CartItem> getCartItems(String email) {
        User user = userRepo.findByEmail(email).orElseThrow();
        return cartRepo.findByUser(user);
    }

    // ✅ CLEAR CART AFTER CHECKOUT
    @Transactional
    public void clearCart(String email) {
        User user = userRepo.findByEmail(email).orElseThrow();
        cartRepo.deleteByUser(user);
    }

    @Transactional
    public void remove(User user, Long bookId) {
        cartRepo.deleteByUserAndBook_BookId(user, bookId);
    }
    @Transactional
    public void removeByCartItemId(Long cartItemId) {
        cartRepo.deleteById(cartItemId);
    }

}
