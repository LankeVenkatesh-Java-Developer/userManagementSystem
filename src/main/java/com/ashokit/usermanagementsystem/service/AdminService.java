package com.ashokit.usermanagementsystem.service;

import com.ashokit.usermanagementsystem.dto.request.AdminCreateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminResetPasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminUpdateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.response.AdminDashboardResponse;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.dto.response.PageResponse;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;

public interface AdminService {

    PageResponse<CounsellorResponse> searchCounsellors(String search, String status, String role,
                                                     int page, int size, String sort);

    CounsellorResponse getCounsellor(Long id);

    CounsellorResponse createCounsellor(AdminCreateCounsellorRequest request);

    CounsellorResponse updateCounsellor(Long id, AdminUpdateCounsellorRequest request,
                                        CustomUserDetails currentUser);

    void resetPassword(Long id, AdminResetPasswordRequest request);

    AdminDashboardResponse getDashboardStats();
}
