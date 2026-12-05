package com.ashokit.usermanagementsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "changepassword";
    }

    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard";
    }

    @GetMapping("/admin")
    public String adminDashboardPage() {
        return "redirect:/dashboard";
    }

    @GetMapping("/admin/counsellors")
    public String adminCounsellorsPage() {
        return "admin/counsellors";
    }
}
