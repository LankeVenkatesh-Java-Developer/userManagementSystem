package com.ashokit.usermanagementsystem.dto.response;

import com.ashokit.usermanagementsystem.entity.Counsellor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CounsellorResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String status;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;

    private String gender;
    private LocalDate dateOfBirth;
    private String designation;
    private String department;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String profileImageUrl;
    private int profileCompletion;

    public static CounsellorResponse from(Counsellor counsellor) {
        CounsellorResponse response = new CounsellorResponse();
        response.setId(counsellor.getId());
        response.setName(counsellor.getName());
        response.setEmail(counsellor.getEmail());
        response.setPhone(counsellor.getPhone());
        response.setStatus(counsellor.getStatus());
        response.setRole(counsellor.getRole() != null && !counsellor.getRole().isBlank()
                ? counsellor.getRole() : "COUNSELLOR");
        response.setCreatedAt(counsellor.getCreatedAt());
        response.setUpdatedAt(counsellor.getUpdatedAt());
        response.setLastLoginAt(counsellor.getLastLoginAt());
        response.setGender(counsellor.getGender());
        response.setDateOfBirth(counsellor.getDateOfBirth());
        response.setDesignation(counsellor.getDesignation());
        response.setDepartment(counsellor.getDepartment());
        response.setAddress(counsellor.getAddress());
        response.setCity(counsellor.getCity());
        response.setState(counsellor.getState());
        response.setCountry(counsellor.getCountry());
        response.setPostalCode(counsellor.getPostalCode());
        if (counsellor.getProfileImage() != null && !counsellor.getProfileImage().isBlank()) {
            response.setProfileImageUrl("/uploads/" + counsellor.getProfileImage());
        }
        response.setProfileCompletion(computeCompletion(counsellor));
        return response;
    }

    /**
     * Completion = share of meaningful profile fields that are filled.
     * Required fields (name, email, phone) always count; optional profile
     * fields and a profile photo increase the percentage.
     */
    private static int computeCompletion(Counsellor c) {
        Object[] optional = {
                c.getGender(), c.getDateOfBirth(),
                c.getDesignation(), c.getDepartment(), c.getAddress(),
                c.getCity(), c.getState(), c.getCountry(), c.getPostalCode(),
                c.getProfileImage()
        };
        int filled = 0;
        int total = 3 + optional.length; // name, email, phone + optional fields
        if (has(c.getName())) filled++;
        if (has(c.getEmail())) filled++;
        if (has(c.getPhone())) filled++;
        for (Object v : optional) {
            if (v instanceof String s) {
                if (has(s)) filled++;
            } else if (v != null) {
                filled++;
            }
        }
        return total == 0 ? 0 : (int) Math.round((filled * 100.0) / total);
    }

    private static boolean has(String v) {
        return v != null && !v.isBlank();
    }
}
