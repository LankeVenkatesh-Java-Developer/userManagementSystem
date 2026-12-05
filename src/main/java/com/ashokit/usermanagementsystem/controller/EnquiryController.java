package com.ashokit.usermanagementsystem.controller;

import com.ashokit.usermanagementsystem.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Placeholder for the enquiry module. The endpoint is protected and returns an
 * empty list until the enquiry entity/service is implemented (tracked as a
 * separate requirement in the BDD).
 */
@RestController
@RequestMapping("/api/v1/enquiries")
@Tag(name = "Enquiries", description = "Student enquiries managed by counsellors")
@SecurityRequirement(name = "bearerAuth")
public class EnquiryController {

    @Operation(summary = "List enquiries for the logged-in counsellor")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Object>>> getEnquiries() {
        return ResponseEntity.ok(ApiResponse.success("No enquiries found", List.of()));
    }
}
