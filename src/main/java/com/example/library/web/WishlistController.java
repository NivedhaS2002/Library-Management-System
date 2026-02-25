package com.example.library.web;

import com.example.library.domain.*;
import com.example.library.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final BookCatalogService bookService;
    private final UserService userService;
    private final CartService cartService;

    public WishlistController(WishlistService wishlistService,
                              BookCatalogService bookService, UserService userService, CartService cartService) {
        this.wishlistService = wishlistService;
        this.bookService = bookService;
		this.userService = userService;
		this.cartService = cartService;
    }

    @PostMapping("/add/{bookId}")
    public String add(@PathVariable Long bookId,
                      Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        String email = principal.getName(); // logged-in email
        User user = userService.findByEmail(email);

        BookRecord book = bookService.findById(bookId);
        wishlistService.add(user, book);
        
        

        return "redirect:/books";
    }


    @GetMapping
    public String view(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        String email = principal.getName();
        User user = userService.findByEmail(email);

        model.addAttribute(
            "wishlist",
            wishlistService.getUserWishlist(user)
        );

        return "wishlist";
    }

    @PostMapping("/remove/{bookId}")
    public String remove(@PathVariable Long bookId,
                         Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());
        wishlistService.remove(user, bookId);

        return "redirect:/wishlist";
    }
    @PostMapping("/move-to-cart/{bookId}")
    public String moveToCart(@PathVariable Long bookId,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        String email = principal.getName();
        User user = userService.findByEmail(email);

        BookRecord book = bookService.findById(bookId);

        // 1. remove from wishlist
        wishlistService.remove(user, bookId);

        // 2. add to cart
        cartService.add(user, book);

        // 3. success message
        redirectAttributes.addFlashAttribute(
            "success",
            "✅ Book added to cart successfully!"
        );

        // 4. stay on wishlist page
        return "redirect:/wishlist";
    }


}
