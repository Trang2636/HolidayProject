package com.library_management_system.controller;

import com.library_management_system.dto.reader.ReaderRequest;
import com.library_management_system.entity.Employee;
import com.library_management_system.entity.Reader;
import com.library_management_system.entity.User;
import com.library_management_system.enums.Gender;
import com.library_management_system.enums.UserStatus;
import com.library_management_system.repository.EmployeeRepository;
import com.library_management_system.repository.ReaderRepository;
import com.library_management_system.repository.UserRepository;
import com.library_management_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final EmployeeRepository employeeRepository;
    private final UserService userService;

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = findCurrentUser(userDetails);
        model.addAttribute("currentPage", "profile");
        model.addAttribute("user", user);
        model.addAttribute("reader", readerRepository.findByUserId(user.getId()).orElse(null));
        model.addAttribute("employee", employeeRepository.findByUserId(user.getId()).orElse(null));
        model.addAttribute("genders", Gender.values());
        model.addAttribute("statuses", UserStatus.values());
        return "users/profile";
    }

    @PostMapping("/profile/reader")
    public String updateReaderProfile(@AuthenticationPrincipal UserDetails userDetails,
                                      ReaderRequest request,
                                      RedirectAttributes redirectAttributes) {
        User user = findCurrentUser(userDetails);
        Reader reader = readerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Tai khoan chua co ho so doc gia"));
        request.setStatus(reader.getStatus());
        userService.updateProfile(reader.getId(), request);
        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat ho so thanh cong");
        return "redirect:/profile";
    }

    @PostMapping("/profile/employee")
    public String updateEmployeeProfile(@AuthenticationPrincipal UserDetails userDetails,
                                        Employee request,
                                        RedirectAttributes redirectAttributes) {
        User user = findCurrentUser(userDetails);
        Employee employee = employeeRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Tai khoan chua co ho so nhan vien"));
        employee.setFullName(request.getFullName());
        employee.setPhone(request.getPhone());
        employee.setEmail(request.getEmail());
        employee.setAddress(request.getAddress());
        employee.setPosition(request.getPosition());
        employeeRepository.save(employee);
        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat ho so thanh cong");
        return "redirect:/profile";
    }

    private User findCurrentUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tai khoan dang nhap"));
    }
}
