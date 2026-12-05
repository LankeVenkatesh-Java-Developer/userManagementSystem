package com.ashokit.usermanagementsystem.controller;

import com.ashokit.usermanagementsystem.dto.response.ApiResponse;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import com.ashokit.usermanagementsystem.service.AdminService;
import com.ashokit.usermanagementsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Role-based dashboard summary")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final UserService userService;
    private final AdminService adminService;

    public DashboardController(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    @Operation(summary = "Get dashboard summary for the logged-in user (role-aware)")
    @GetMapping
    public ResponseEntity<ApiResponse<Object>> getDashboard(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (isAdmin(currentUser)) {
            return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved",
                    adminService.getDashboardStats()));
        }
        CounsellorResponse profile = userService.getCurrentProfile(currentUser);
        Map<String, Object> summary = Map.of(
                "name", profile.getName(),
                "email", profile.getEmail(),
                "status", profile.getStatus(),
                "role", profile.getRole() != null ? profile.getRole() : "COUNSELLOR",
                "profileCompletion", profile.getProfileCompletion(),
                "memberSince", String.valueOf(profile.getCreatedAt()),
                "totalEnquiries", 0
        );
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", summary));
    }

    private boolean isAdmin(CustomUserDetails user) {
        return user.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
