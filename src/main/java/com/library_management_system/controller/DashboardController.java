package com.library_management_system.controller;

import com.library_management_system.service.CirculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final CirculationService circulationService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("currentPage", "dashboard");
        model.addAttribute("stats", circulationService.dashboardStats());
        model.addAttribute("recentBorrows", circulationService.recentBorrows(5));
        return "dashboard";
    }
}
