package com.library_management_system.controller;

import com.library_management_system.dto.book.BookRequest;
import com.library_management_system.dto.book.BookResponse;
import com.library_management_system.dto.book.BookSearchRequest;
import com.library_management_system.dto.common.PageResponse;
import com.library_management_system.repository.AuthorRepository;
import com.library_management_system.repository.CategoryRepository;
import com.library_management_system.repository.PublisherRepository;
import com.library_management_system.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("publishers", publisherRepository.findAll());
    }

    // ========== Danh sách + Tìm kiếm ==========

    @GetMapping
    public String list(
            @ModelAttribute BookSearchRequest searchRequest,
            @RequestParam(defaultValue = "0")    int page,
            @RequestParam(defaultValue = "10")   int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "ASC")   String sortDir,
            Model model
    ) {
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDir(sortDir);

        PageResponse<BookResponse> result = bookService.searchBooks(searchRequest);
        model.addAttribute("books",        result);
        model.addAttribute("searchRequest", searchRequest);
        return "books/list";
    }

    // ========== Chi tiết ==========

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        BookResponse book = bookService.findById(id);
        model.addAttribute("book", book);
        return "books/detail";
    }

    // ========== Tạo mới ==========

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("bookRequest", new BookRequest());
        return "books/form";
    }

    @PostMapping("/save")
    public String create(
            @Valid @ModelAttribute("bookRequest") BookRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "books/form";
        }
        try {
            BookResponse created = bookService.createBook(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Thêm sách \"" + created.getTitle() + "\" thành công!");
            return "redirect:/books";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "books/form";
        }
    }

    // ========== Cập nhật ==========

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        BookResponse book = bookService.findById(id);

        // Map Response → Request để điền sẵn form
        BookRequest request = new BookRequest();
        request.setIsbn(book.getIsbn());
        request.setTitle(book.getTitle());
        request.setQuantity(book.getQuantity());
        request.setPrice(book.getPrice());
        request.setCategoryId(book.getCategoryId());
        request.setAuthorId(book.getAuthorId());
        request.setPublisherId(book.getPublisherId());
        request.setStatus(book.getStatus());

        model.addAttribute("bookRequest", request);
        model.addAttribute("bookId", id);
        return "books/form";
    }

    @PostMapping("/update/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("bookRequest") BookRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bookId", id);
            return "books/form";
        }
        try {
            BookResponse updated = bookService.updateBook(id, request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cập nhật sách \"" + updated.getTitle() + "\" thành công!");
            return "redirect:/books";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("bookId", id);
            return "books/form";
        }
    }

    // ========== Xóa ==========

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sách thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/books";
    }

}
