package com.library_management_system.controller;

import com.library_management_system.entity.Author;
import com.library_management_system.entity.Category;
import com.library_management_system.entity.Publisher;
import com.library_management_system.repository.AuthorRepository;
import com.library_management_system.repository.CategoryRepository;
import com.library_management_system.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("currentPage", "categories");
        model.addAttribute("categories", categoryRepository.findAll());
        return "catalog/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required = false) Long id,
                               @RequestParam String categoryName,
                               @RequestParam(required = false) String description,
                               RedirectAttributes redirectAttributes) {
        Category category = id == null ? new Category() : categoryRepository.findById(id).orElse(new Category());
        category.setCategoryName(categoryName);
        category.setDescription(description);
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Luu the loai thanh cong");
        return "redirect:/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa the loai thanh cong");
        return "redirect:/categories";
    }

    @GetMapping("/authors")
    public String authors(Model model) {
        model.addAttribute("currentPage", "authors");
        model.addAttribute("authors", authorRepository.findAll());
        return "catalog/authors";
    }

    @PostMapping("/authors/save")
    public String saveAuthor(@RequestParam(required = false) Long id,
                             @RequestParam String authorName,
                             @RequestParam(required = false) LocalDate birthday,
                             @RequestParam(required = false) String nationality,
                             @RequestParam(required = false) String biography,
                             RedirectAttributes redirectAttributes) {
        Author author = id == null ? new Author() : authorRepository.findById(id).orElse(new Author());
        author.setAuthorName(authorName);
        author.setBirthday(birthday);
        author.setNationality(nationality);
        author.setBiography(biography);
        authorRepository.save(author);
        redirectAttributes.addFlashAttribute("successMessage", "Luu tac gia thanh cong");
        return "redirect:/authors";
    }

    @PostMapping("/authors/delete/{id}")
    public String deleteAuthor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        authorRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa tac gia thanh cong");
        return "redirect:/authors";
    }

    @GetMapping("/publishers")
    public String publishers(Model model) {
        model.addAttribute("currentPage", "publishers");
        model.addAttribute("publishers", publisherRepository.findAll());
        return "catalog/publishers";
    }

    @PostMapping("/publishers/save")
    public String savePublisher(@RequestParam(required = false) Long id,
                                @RequestParam String publisherName,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String website,
                                RedirectAttributes redirectAttributes) {
        Publisher publisher = id == null ? new Publisher() : publisherRepository.findById(id).orElse(new Publisher());
        publisher.setPublisherName(publisherName);
        publisher.setAddress(address);
        publisher.setEmail(email);
        publisher.setPhone(phone);
        publisher.setWebsite(website);
        publisherRepository.save(publisher);
        redirectAttributes.addFlashAttribute("successMessage", "Luu nha xuat ban thanh cong");
        return "redirect:/publishers";
    }

    @PostMapping("/publishers/delete/{id}")
    public String deletePublisher(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        publisherRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa nha xuat ban thanh cong");
        return "redirect:/publishers";
    }
}
