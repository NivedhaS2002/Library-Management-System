package com.example.library.web;

import com.example.library.domain.BookRecord;
import com.example.library.domain.BookStatus;
import com.example.library.domain.User;
import com.example.library.repository.UserRepository;
import com.example.library.service.BookCatalogService;
import com.example.library.service.OnlineUserService;
import com.example.library.service.OrderService;
import com.example.library.util.ExcelBookReader;
import com.example.library.util.ExcelBookWriter;
import com.example.library.util.PdfPreviewUtil;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.List;

@Controller
@RequestMapping("/books")
public class BookWebController {

    private final BookCatalogService service;
    private final SessionRegistry sessionRegistry;
    private final UserRepository userRepository;
    private final OnlineUserService onlineUserService;
    private final OrderService orderService;

    public BookWebController(BookCatalogService service,
                             SessionRegistry sessionRegistry,
                             UserRepository userRepository,
                             OnlineUserService onlineUserService, OrderService orderService) {
        this.service = service;
        this.sessionRegistry = sessionRegistry;
        this.userRepository = userRepository;
        this.onlineUserService = onlineUserService;
		this.orderService = orderService;
    }

    /* ===============================
       LIST BOOKS (ADMIN + USER)
       APPROVED ONLY
    ================================ */
    @GetMapping
    public String listBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            Model model,
            Authentication authentication) {

        var bookPage = service.findAllApprovedPaged(author, genre, page, size);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("totalItems", bookPage.getTotalElements());
        model.addAttribute("bookForm", new BookRecord());

        // ✅ SAFE AUTH HANDLING (FIXED)
        final String currentUserEmail =
                (authentication != null
                        && authentication.isAuthenticated()
                        && !"anonymousUser".equals(authentication.getName()))
                        ? authentication.getName()
                        : null;

        model.addAttribute("currentUser", currentUserEmail);

        if (currentUserEmail != null) {
            model.addAttribute(
                    "onlineUsers",
                    onlineUserService.getOnlineUsers()
                            .stream()
                            .filter(email -> !email.equals(currentUserEmail))
                            .toList()
            );
        } else {
            model.addAttribute("onlineUsers", List.of());
        }

        return "book-list";
    }


    /* ===============================
       SAVE BOOK (AUTHOR)
       ALWAYS → PENDING
    ================================ */
    @PostMapping("/save")
    @PreAuthorize("hasRole('AUTHOR')")
    public String saveBook(
            @ModelAttribute BookRecord book,
            @RequestParam(value = "bookImage", required = false) MultipartFile bookImage,
            @RequestParam(value = "fullPdf", required = false) MultipartFile fullPdf,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        User currentUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        try {
            /* ===============================
               IMAGE UPLOAD
            ================================ */
            String imageUrl = "/images/default-book.png";

            Path imageDir = Paths.get("uploads/images");
            Files.createDirectories(imageDir);

            if (bookImage != null && !bookImage.isEmpty()) {
                String imageName =
                        UUID.randomUUID() + "_" + bookImage.getOriginalFilename();

                Files.copy(
                        bookImage.getInputStream(),
                        imageDir.resolve(imageName),
                        StandardCopyOption.REPLACE_EXISTING
                );

                imageUrl = "/uploads/images/" + imageName;
            }

            /* ===============================
               PDF UPLOAD + AUTO PREVIEW
            ================================ */
            String fullPdfUrl = null;
            String previewPdfUrl = null;

            if (fullPdf != null && !fullPdf.isEmpty()) {

                Path pdfDir = Paths.get("uploads/pdfs");
                Files.createDirectories(pdfDir);

                // FULL PDF
                String fullPdfName =
                        UUID.randomUUID() + "_" + fullPdf.getOriginalFilename();
                Path fullPdfPath = pdfDir.resolve(fullPdfName);

                Files.copy(
                        fullPdf.getInputStream(),
                        fullPdfPath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                // PREVIEW PDF (AUTO GENERATED)
                String previewPdfName = "preview_" + fullPdfName;
                Path previewPdfPath = pdfDir.resolve(previewPdfName);

                PdfPreviewUtil.generatePreview(
                        fullPdfPath.toFile(),
                        previewPdfPath.toFile(),
                        3   // 👈 number of preview pages
                );

                fullPdfUrl = "/uploads/pdfs/" + fullPdfName;
                previewPdfUrl = "/uploads/pdfs/" + previewPdfName;
            }

            /* ===============================
               EDIT → CREATE PENDING COPY
            ================================ */
            if (book.getBookId() != null) {

                BookRecord original = service.findById(book.getBookId());

                BookRecord pending = new BookRecord();
                pending.setTitle(book.getTitle());
                pending.setAuthor(book.getAuthor());
                pending.setGenre(book.getGenre());
                pending.setPublicationYear(book.getPublicationYear());

                pending.setImageUrl(
                        bookImage == null || bookImage.isEmpty()
                                ? original.getImageUrl()
                                : imageUrl
                );

                pending.setFullPdfUrl(
                        fullPdfUrl != null
                                ? fullPdfUrl
                                : original.getFullPdfUrl()
                );

                pending.setPreviewPdfUrl(
                        previewPdfUrl != null
                                ? previewPdfUrl
                                : original.getPreviewPdfUrl()
                );

                pending.setCreatedBy(currentUser);
                pending.setStatus(BookStatus.PENDING);
                pending.setParentBook(original);

                service.save(pending);

                redirectAttributes.addFlashAttribute(
                        "info",
                        "Update sent for admin approval"
                );
            }

            /* ===============================
               NEW BOOK
            ================================ */
            else {
                book.setCreatedBy(currentUser);
                book.setStatus(BookStatus.PENDING);
                book.setImageUrl(imageUrl);
                book.setFullPdfUrl(fullPdfUrl);
                book.setPreviewPdfUrl(previewPdfUrl);

                service.save(book);

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Book added and sent for approval"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Failed to save book"
            );
        }

        return "redirect:/books";
    }


    /* ===============================
       VIEW BOOK
       =============================== */
    @GetMapping("/{id}")
    public String viewBook(@PathVariable Long id, Model model) {

        BookRecord book = service.findById(id);

        model.addAttribute("book", book);
        model.addAttribute(
                "recommendedBooks",
                service.getRoundRobinRecommendations(
                        book.getGenre(),
                        book.getPublicationYear(),
                        book.getBookId()
                )
        );


        return "book-details";
    }



    /* ===============================
       EDIT BOOK (AUTHOR – OWN)
    ================================ */
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('AUTHOR')")
    public String editBook(
            @PathVariable Long id,
            Model model,
            Authentication authentication) {

        BookRecord book = service.findById(id);

        if (!book.getCreatedBy().getEmail()
                .equals(authentication.getName())) {
            throw new AccessDeniedException("Not allowed");
        }

        model.addAttribute("bookForm", book);
        model.addAttribute(
                "books",
                service.findAllApproved(null, null)
        );

        return "book-list";
    }

    /* ===============================
       DELETE BOOK (ADMIN / OWNER)
    ================================ */
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUTHOR')")
    public String deleteBook(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        BookRecord book = service.findById(id);

        boolean isAdmin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getAuthority()
                                .equals("ROLE_ADMIN"));

        boolean isOwner =
                book.getCreatedBy() != null &&
                book.getCreatedBy().getEmail()
                        .equals(authentication.getName());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Not allowed");
        }

        service.delete(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Book deleted successfully"
        );

        return "redirect:/books";
    }

    /* ===============================
       PDF DOWNLOADS
       =============================== */
    @GetMapping("/download-pdf")
    public String downloadFilteredPdf(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {

        try {
            response.setContentType("application/pdf");
            response.setHeader(
                "Content-Disposition",
                "attachment; filename=filtered-books.pdf"
            );

            service.generateFilteredPdf(author, genre, response);
            return null; // PDF streamed

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                "error",
                e.getMessage()
            );
            return "redirect:/books";
        }
    }


    @GetMapping("/{id}/download-pdf")
    public void downloadSingleBookPdf(
            @PathVariable Long id,
            HttpServletResponse response) {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=book-" + id + ".pdf"
        );

        service.generateSingleBookPdf(id, response);
    }

    @GetMapping("/download-all-pdf")
    public void downloadAllBooksPdf(
            HttpServletResponse response) {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=all-books.pdf"
        );

        service.generateBulkPdf(response);
    }

    /* ===============================
       EXCEL UPLOAD (AUTHOR)
    ================================ */
    @PostMapping("/upload-excel")
    @PreAuthorize("hasRole('AUTHOR')")
    public String uploadBooksExcel(
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User currentUser = userRepository
                    .findByEmail(authentication.getName())
                    .orElseThrow();

            List<BookRecord> books = ExcelBookReader.read(file);

            for (BookRecord book : books) {
                book.setCreatedBy(currentUser);
                book.setStatus(BookStatus.PENDING);
                service.save(book);
                ExcelBookWriter.write(book);
            }

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Books uploaded and sent for approval"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Excel upload failed"
            );
        }

        return "redirect:/books";
    }
    @GetMapping("/{id}/download-ebook")
    @PreAuthorize("hasRole('USER')")
    public void downloadEbook(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletResponse response
    ) throws Exception {

        BookRecord book = service.findById(id);

        if (book.getFullPdfUrl() == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Ebook not available"
            );
            return;
        }

        String userEmail = authentication.getName();

        // 🔐 PURCHASE CHECK
        if (!orderService.hasPurchased(userEmail, id)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Please purchase this book to download the ebook"
            );
            return;
        }

        Path filePath = Paths.get(
                book.getFullPdfUrl().replaceFirst("^/uploads/", "uploads/")
        );

        if (!Files.exists(filePath)) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "File not found"
            );
            return;
        }

        response.setContentType("application/pdf");
        response.setContentLengthLong(Files.size(filePath));
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + book.getTitle() + ".pdf\""
        );

        Files.copy(filePath, response.getOutputStream());
        response.getOutputStream().flush();
    }

    @GetMapping("/{id}/preview")
    public void previewBook(
            @PathVariable Long id,
            HttpServletResponse response
    ) throws Exception {

        BookRecord book = service.findById(id);

        if (book.getPreviewPdfUrl() == null) {
            response.sendError(404, "Preview not available");
            return;
        }

        Path filePath = Paths.get(
                book.getPreviewPdfUrl().replaceFirst("^/uploads/", "uploads/")
        );

        response.setContentType("application/pdf");

        // 🔥 INLINE (opens in browser)
        response.setHeader("Content-Disposition", "inline");

        Files.copy(filePath, response.getOutputStream());
    }



}
