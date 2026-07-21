package com.library_management_system.controller;

import com.library_management_system.dto.auth.RegisterRequest;
import com.library_management_system.dto.reader.ReaderRequest;
import com.library_management_system.enums.Gender;
import com.library_management_system.enums.UserStatus;
import com.library_management_system.repository.ReaderRepository;
import com.library_management_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderRepository readerRepository;
    private final UserService userService;

    @GetMapping("/readers")
    public String readers(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("currentPage", "readers");
        model.addAttribute("readers", keyword == null || keyword.isBlank()
                ? readerRepository.findAll()
                : readerRepository.findByFullNameContainingIgnoreCase(keyword, PageRequest.of(0, 50)).getContent());
        model.addAttribute("keyword", keyword);
        return "users/readers";
    }

    @GetMapping("/readers/new")
    public String newReader(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        model.addAttribute("genders", Gender.values());
        return "users/reader-form";
    }

    @PostMapping("/readers/save")
    public String saveReader(RegisterRequest request, RedirectAttributes redirectAttributes) {
        userService.register(request);
        redirectAttributes.addFlashAttribute("successMessage", "Them doc gia thanh cong");
        return "redirect:/readers";
    }

    @PostMapping("/readers/update/{id}")
    public String updateReader(@PathVariable Long id, ReaderRequest request, RedirectAttributes redirectAttributes) {
        userService.updateProfile(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat doc gia thanh cong");
        return "redirect:/readers";
    }

    @PostMapping("/readers/lock/{userId}")
    public String lockReader(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        userService.lockUser(userId);
        redirectAttributes.addFlashAttribute("successMessage", "Da khoa tai khoan");
        return "redirect:/readers";
    }

    @PostMapping("/readers/unlock/{userId}")
    public String unlockReader(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        userService.unlockUser(userId);
        redirectAttributes.addFlashAttribute("successMessage", "Da mo khoa tai khoan");
        return "redirect:/readers";
    }

    @PostMapping("/readers/delete/{userId}")
    public String deleteReader(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        userService.deleteUser(userId);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa doc gia thanh cong");
        return "redirect:/readers";
    }

}
