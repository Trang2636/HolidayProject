package com.library_management_system.controller;

import com.library_management_system.entity.User;
import com.library_management_system.enums.Role;
import com.library_management_system.enums.UserStatus;
import com.library_management_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("currentPage", "accounts");
        model.addAttribute("accounts", userRepository.findAll());
        model.addAttribute("roles", Role.values());
        model.addAttribute("statuses", UserStatus.values());
        return "users/accounts";
    }

    @PostMapping("/accounts/update/{id}")
    public String updateAccount(@PathVariable Long id,
                                @RequestParam Role role,
                                @RequestParam UserStatus status,
                                RedirectAttributes redirectAttributes) {
        User user = findUser(id);
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("Khong the bo quyen admin cuoi cung");
        }
        user.setRole(role);
        user.setStatus(status);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat tai khoan thanh cong");
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/reset-password/{id}")
    public String resetPassword(@PathVariable Long id,
                                @RequestParam(defaultValue = "Abc123") String password,
                                RedirectAttributes redirectAttributes) {
        User user = findUser(id);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Dat lai mat khau thanh cong");
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/delete/{id}")
    public String deleteAccount(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = findUser(id);
        if (user.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("Khong the xoa admin cuoi cung");
        }
        userRepository.delete(user);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa tai khoan thanh cong");
        return "redirect:/accounts";
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tai khoan"));
    }
}
