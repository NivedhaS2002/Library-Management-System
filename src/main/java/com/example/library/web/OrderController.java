package com.example.library.web;

import com.example.library.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping("/orders")
    public String myOrders(Authentication auth, Model model) {
        model.addAttribute("orders",
                orderService.getUserOrders(auth.getName()));
        return "orders";
    }

    @GetMapping("/orders/success")
    public String orderSuccess(Authentication auth, Model model) {
        String email = auth.getName();
        model.addAttribute("orders", orderService.getUserOrders(email));
        return "order-success";
    }
    @PostMapping("/orders/item/delete/{itemId}")
    public String deleteOrderItem(@PathVariable Long itemId) {
        orderService.deleteOrderItem(itemId);
        return "redirect:/orders";
    }

}
