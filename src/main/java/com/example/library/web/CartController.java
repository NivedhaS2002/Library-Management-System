package com.example.library.web;

import com.example.library.domain.*;
import com.example.library.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final BookCatalogService bookService;
    private final UserService userService;

    public CartController(CartService cartService,
                          BookCatalogService bookService,
                          UserService userService) {
        this.cartService = cartService;
        this.bookService = bookService;
        this.userService = userService;
    }

    // ================= ADD TO CART =================
    @PostMapping("/add/{bookId}")
    public String addToCart(@PathVariable Long bookId,
                            Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());
        BookRecord book = bookService.findById(bookId);

        cartService.add(user, book);

        return "redirect:/books";
    }

    // ================= VIEW CART =================
    @GetMapping
    public String viewCart(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());
        List<CartItem> cartItems = cartService.getUserCart(user);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartCount", cartItems.size());
        model.addAttribute("userEmail", user.getEmail());

        return "cart";
    }

    // ================= REMOVE CART ITEM =================
    @GetMapping("/remove/{cartItemId}")
    public String removeCartItem(@PathVariable Long cartItemId,
                                 Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        cartService.removeByCartItemId(cartItemId);

        return "redirect:/cart";
    }
}
