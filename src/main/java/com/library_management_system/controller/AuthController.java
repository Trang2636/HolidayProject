package com.library_management_system.controller;

import com.library_management_system.dto.auth.ChangePasswordRequest;
import com.library_management_system.dto.auth.RegisterRequest;
import com.library_management_system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // ========== Login ==========

    /**
     * GET /auth/login - Hiển thị trang đăng nhập
     * Quá trình authenticate thực tế do Spring Security xử lý tại POST /auth/login
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "auth/login";
    }

    // ========== Register ==========

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        // Validate lỗi form
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        // BR: Mật khẩu và xác nhận mật khẩu phải khớp (cross-field validation)
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            model.addAttribute("passwordError", "Mật khẩu xác nhận không khớp");
            return "auth/register";
        }

        try {
            userService.register(request);
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/auth/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
    }

    // ========== Change Password ==========

    @GetMapping("/change-password")
    public String showChangePasswordPage(Model model) {
        model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        return "auth/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/change-password";
        }

        try {
            // Lấy userId từ username của người đang đăng nhập
            var loginInfo = userService.getCurrentUserInfo(userDetails.getUsername());
            userService.changePassword(loginInfo.getId(), request);
            redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
            return "redirect:/auth/change-password";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/change-password";
        }
    }

    // ========== Logout ==========
    // Logout được xử lý bởi Spring Security (POST /auth/logout)
    // Khai báo ở SecurityConfig, không cần viết lại ở đây.

}
