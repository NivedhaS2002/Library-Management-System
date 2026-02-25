package com.example.library.web;

import com.example.library.domain.User;
import com.example.library.service.CartService;
import com.example.library.service.OrderService;
import com.example.library.service.UserService;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService,
                              OrderService orderService,
                              UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
    }

    // SHOW CHECKOUT PAGE
    @GetMapping
    public String checkoutPage(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());
        var cartItems = cartService.getUserCart(user);

        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartCount", cartItems.size());

        return "checkout";
    }

    // CONFIRM CHECKOUT
    @PostMapping("/confirm")
    public String confirmCheckout(Principal principal) {

        User user = userService.findByEmail(principal.getName());

        orderService.placeOrder(user);

        return "redirect:/checkout/success";
    }

    // SUCCESS PAGE
    @GetMapping("/success")
    public String success() {
        return "checkout-success";
    }
}

