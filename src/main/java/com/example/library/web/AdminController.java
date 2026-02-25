package com.example.library.web;

import com.example.library.domain.BookRecord;
import com.example.library.domain.BookStatus;
import com.example.library.service.BookCatalogService;
import com.example.library.service.OnlineUserService;
import com.example.library.service.OrderService;
import com.example.library.service.UserService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final BookCatalogService service;
    private final UserService userService;
    private final OnlineUserService onlineUserService;
    private final OrderService adminOrderService;
    public AdminController(BookCatalogService service,
                           UserService userService,
                           OnlineUserService onlineUserService, OrderService adminOrderService) {
        this.service = service;
        this.userService = userService;
        this.onlineUserService = onlineUserService;
		this.adminOrderService = adminOrderService;
    }

    /* ===============================
       USERS
    ================================ */
    @GetMapping("/users")
    public String users(Model model, Authentication auth) {
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("currentEmail", auth.getName());
        model.addAttribute("page", "users");
        return "admin/admin-users";
    }

    @GetMapping("/online-users")
    public String onlineUsers(Model model, Authentication auth) {
        model.addAttribute(
                "onlineUsers",
                onlineUserService.getOnlineUserDetails()
        );
        model.addAttribute("currentEmail", auth.getName());
        model.addAttribute("page", "online");
        return "admin/admin-users";
    }

    /* ===============================
       VIEW PENDING BOOKS
    ================================ */
    @GetMapping("/admin-book-approvals")
    public String pendingBooks(Model model) {
        model.addAttribute(
                "books",
                service.findByStatus(BookStatus.PENDING)
        );
        model.addAttribute("page", "books");
        return "admin/admin-book-approvals";
    }

    /* ===============================
       APPROVE BOOK
    ================================ */
    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {

        BookRecord pending = service.findById(id);

        // ✅ EDIT REQUEST
        if (pending.getParentBook() != null) {

            BookRecord original = pending.getParentBook();

            original.setTitle(pending.getTitle());
            original.setAuthor(pending.getAuthor());
            original.setGenre(pending.getGenre());
            original.setPublicationYear(pending.getPublicationYear());
            original.setImageUrl(pending.getImageUrl());
            original.setPreviewPdfUrl(pending.getPreviewPdfUrl());
            original.setFullPdfUrl(pending.getFullPdfUrl());
            original.setStatus(BookStatus.APPROVED);

            service.save(original);

            // ❌ remove pending copy
            service.delete(pending.getBookId());
        }
        // ✅ NEW BOOK
        else {
            pending.setStatus(BookStatus.APPROVED);
            service.save(pending);
        }

        return "redirect:/admin/admin-book-approvals";

    }

    /* ===============================
       REJECT BOOK
    ================================ */
    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {

        BookRecord pending = service.findById(id);

        // ❌ ALWAYS delete rejected requests
        service.delete(pending.getBookId());

        return "redirect:/admin/admin-book-approvals";

    }
    @GetMapping("/orders")
    public String adminOrders(Model model) {

        model.addAttribute(
            "ordersByUser",
            adminOrderService.getOrdersGroupedByUser()
        );

        model.addAttribute("page", "orders");
        return "admin/admin-orders"; // 🔥 must match HTML name
    }
}
