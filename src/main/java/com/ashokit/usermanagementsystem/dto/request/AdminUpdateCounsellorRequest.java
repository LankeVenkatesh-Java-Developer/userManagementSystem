package com.ashokit.usermanagementsystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUpdateCounsellorRequest {

    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String name;

    @Email(message = "Invalid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(regexp = UpdateProfileRequest.PHONE_PATTERN,
            message = "Mobile number must be a valid 10-digit Indian mobile number")
    private String phone;

    @Pattern(regexp = "(?i)^(admin|counsellor)$", message = "Role must be ADMIN or COUNSELLOR")
    private String role;

    @Pattern(regexp = "(?i)^(active|disabled|pending)$", message = "Status must be ACTIVE, DISABLED or PENDING")
    private String status;
}
