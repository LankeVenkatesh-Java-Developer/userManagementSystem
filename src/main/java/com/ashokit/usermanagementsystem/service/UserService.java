package com.ashokit.usermanagementsystem.service;

import com.ashokit.usermanagementsystem.dto.request.ChangePasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.UpdateProfileRequest;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    CounsellorResponse getCurrentProfile(CustomUserDetails currentUser);

    CounsellorResponse updateProfile(CustomUserDetails currentUser, UpdateProfileRequest request);

    CounsellorResponse updateProfilePhoto(CustomUserDetails currentUser, MultipartFile file);

    void changePassword(CustomUserDetails currentUser, ChangePasswordRequest request);
}
