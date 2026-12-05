package com.ashokit.usermanagementsystem.controller;

import com.ashokit.usermanagementsystem.dto.request.AdminCreateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminResetPasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminUpdateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.response.AdminDashboardResponse;
import com.ashokit.usermanagementsystem.dto.response.ApiResponse;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.dto.response.PageResponse;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import com.ashokit.usermanagementsystem.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Admin-only counsellor and portal management")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "Admin dashboard statistics")
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved",
                adminService.getDashboardStats()));
    }

    @Operation(summary = "Search and list counsellor accounts (paginated)")
    @GetMapping("/counsellors")
    public ResponseEntity<ApiResponse<PageResponse<CounsellorResponse>>> searchCounsellors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Counsellors retrieved",
                adminService.searchCounsellors(search, status, role, page, size, sort)));
    }

    @Operation(summary = "Get a counsellor account by id")
    @GetMapping("/counsellors/{id}")
    public ResponseEntity<ApiResponse<CounsellorResponse>> getCounsellor(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Counsellor retrieved",
                adminService.getCounsellor(id)));
    }

    @Operation(summary = "Create a new counsellor or admin account")
    @PostMapping("/counsellors")
    public ResponseEntity<ApiResponse<CounsellorResponse>> createCounsellor(
            @Valid @RequestBody AdminCreateCounsellorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Account created",
                adminService.createCounsellor(request)));
    }

    @Operation(summary = "Update a counsellor account (name, email, phone, role, status)")
    @PutMapping("/counsellors/{id}")
    public ResponseEntity<ApiResponse<CounsellorResponse>> updateCounsellor(
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateCounsellorRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Account updated",
                adminService.updateCounsellor(id, request, currentUser)));
    }

    @Operation(summary = "Reset a counsellor's password")
    @PutMapping("/counsellors/{id}/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminResetPasswordRequest request) {
        adminService.resetPassword(id, request);
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
    }
}
