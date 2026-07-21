package com.library_management_system.controller;

import com.library_management_system.entity.Employee;
import com.library_management_system.entity.User;
import com.library_management_system.enums.Role;
import com.library_management_system.enums.UserStatus;
import com.library_management_system.repository.EmployeeRepository;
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
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/employees")
    public String employees(Model model) {
        model.addAttribute("currentPage", "employees");
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("roles", Role.values());
        model.addAttribute("statuses", UserStatus.values());
        return "users/employees";
    }

    @PostMapping("/employees/save")
    public String saveEmployee(@RequestParam(required = false) Long id,
                               @RequestParam String username,
                               @RequestParam(required = false) String password,
                               @RequestParam Role role,
                               @RequestParam String fullName,
                               @RequestParam String phone,
                               @RequestParam String email,
                               @RequestParam(required = false) String address,
                               @RequestParam(required = false) String position,
                               @RequestParam UserStatus status,
                               RedirectAttributes redirectAttributes) {
        Employee employee = id == null ? new Employee() : employeeRepository.findById(id).orElse(new Employee());
        User user = employee.getUser();
        if (user == null) {
            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException("Username da ton tai");
            }
            user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(password == null || password.isBlank() ? "Abc123" : password))
                    .role(role)
                    .status(status)
                    .build();
        } else {
            user.setUsername(username);
            user.setRole(role);
            user.setStatus(status);
            if (password != null && !password.isBlank()) {
                user.setPassword(passwordEncoder.encode(password));
            }
        }
        user = userRepository.save(user);
        employee.setUser(user);
        employee.setFullName(fullName);
        employee.setPhone(phone);
        employee.setEmail(email);
        employee.setAddress(address);
        employee.setPosition(position);
        employee.setStatus(status);
        employeeRepository.save(employee);
        redirectAttributes.addFlashAttribute("successMessage", "Luu nhan vien thanh cong");
        return "redirect:/employees";
    }

    @PostMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        employeeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xoa nhan vien thanh cong");
        return "redirect:/employees";
    }
}
