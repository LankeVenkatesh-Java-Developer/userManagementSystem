package com.ashokit.usermanagementsystem.controller;

import com.ashokit.usermanagementsystem.dto.request.ChangePasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.UpdateProfileRequest;
import com.ashokit.usermanagementsystem.dto.response.ApiResponse;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import com.ashokit.usermanagementsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Authenticated counsellor profile management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get the logged-in counsellor's profile")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CounsellorResponse>> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved",
                userService.getCurrentProfile(currentUser)));
    }

    @Operation(summary = "Update the logged-in counsellor's profile")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<CounsellorResponse>> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                userService.updateProfile(currentUser, request)));
    }

    @Operation(summary = "Upload or replace the profile photo (JPG/PNG/WEBP/GIF, max 2 MB)")
    @PostMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CounsellorResponse>> updateMyPhoto(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.success("Profile photo updated",
                userService.updateProfilePhoto(currentUser, file)));
    }

    @Operation(summary = "Change the logged-in counsellor's password")
    @PutMapping("/me/change-password")
    public ResponseEntity<ApiResponse<Void>> changeMyPassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(currentUser, request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
    }
}
