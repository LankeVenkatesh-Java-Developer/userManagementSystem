package com.ashokit.usermanagementsystem.service.impl;

import com.ashokit.usermanagementsystem.dto.request.ChangePasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.UpdateProfileRequest;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.exception.DuplicateEmailException;
import com.ashokit.usermanagementsystem.exception.InvalidFileUploadException;
import com.ashokit.usermanagementsystem.exception.PasswordMismatchException;
import com.ashokit.usermanagementsystem.exception.ResourceNotFoundException;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import com.ashokit.usermanagementsystem.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024; // 2 MB

    private final CounsellorRepository counsellorRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path uploadDir;

    public UserServiceImpl(CounsellorRepository counsellorRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.counsellorRepository = counsellorRepository;
        this.passwordEncoder = passwordEncoder;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    @Transactional(readOnly = true)
    public CounsellorResponse getCurrentProfile(CustomUserDetails currentUser) {
        return CounsellorResponse.from(loadCounsellor(currentUser));
    }

    @Override
    @Transactional
    public CounsellorResponse updateProfile(CustomUserDetails currentUser, UpdateProfileRequest request) {
        Counsellor counsellor = loadCounsellor(currentUser);

        if (request.getName() != null && !request.getName().isBlank()) {
            counsellor.setName(request.getName().trim());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            counsellor.setPhone(request.getPhone().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim().toLowerCase();
            if (!newEmail.equalsIgnoreCase(counsellor.getEmail())
                    && counsellorRepository.existsByEmailIgnoreCaseAndIdNot(newEmail, counsellor.getId())) {
                throw new DuplicateEmailException("An account with this email address already exists");
            }
            counsellor.setEmail(newEmail);
        }

        // Optional profile fields - blank string clears the field
        counsellor.setGender(blankToNull(request.getGender()));
        counsellor.setDateOfBirth(request.getDateOfBirth());
        counsellor.setDesignation(blankToNull(request.getDesignation()));
        counsellor.setDepartment(blankToNull(request.getDepartment()));
        counsellor.setAddress(blankToNull(request.getAddress()));
        counsellor.setCity(blankToNull(request.getCity()));
        counsellor.setState(blankToNull(request.getState()));
        counsellor.setCountry(blankToNull(request.getCountry()));
        counsellor.setPostalCode(blankToNull(request.getPostalCode()));

        Counsellor saved = counsellorRepository.save(counsellor);
        return CounsellorResponse.from(saved);
    }

    @Override
    @Transactional
    public CounsellorResponse updateProfilePhoto(CustomUserDetails currentUser, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileUploadException("No file provided");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new InvalidFileUploadException("Only JPG, PNG, WEBP or GIF images are allowed");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new InvalidFileUploadException("Image size must not exceed 2 MB");
        }

        Counsellor counsellor = loadCounsellor(currentUser);

        String extension = switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
        String filename = "counsellor-" + counsellor.getId() + "-" + UUID.randomUUID() + extension;

        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir)) {
                throw new IOException("Invalid upload path");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            log.error("Failed to store profile image for counsellor {}", counsellor.getId(), ex);
            throw new RuntimeException("Failed to upload profile image");
        }

        // Best-effort cleanup of the previous image file
        if (counsellor.getProfileImage() != null && !counsellor.getProfileImage().isBlank()) {
            try {
                Files.deleteIfExists(uploadDir.resolve(counsellor.getProfileImage()).normalize());
            } catch (IOException ignored) {
                // old file cleanup is best-effort
            }
        }

        counsellor.setProfileImage(filename);
        Counsellor saved = counsellorRepository.save(counsellor);
        return CounsellorResponse.from(saved);
    }

    @Override
    @Transactional
    public void changePassword(CustomUserDetails currentUser, ChangePasswordRequest request) {
        Counsellor counsellor = loadCounsellor(currentUser);

        if (!passwordEncoder.matches(request.getCurrentPassword(), counsellor.getPassword())) {
            throw new PasswordMismatchException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), counsellor.getPassword())) {
            throw new PasswordMismatchException("New password must be different from the current password");
        }

        counsellor.setPassword(passwordEncoder.encode(request.getNewPassword()));
        counsellorRepository.save(counsellor);
        log.info("Password changed for counsellor id={}", counsellor.getId());
    }

    private Counsellor loadCounsellor(CustomUserDetails currentUser) {
        return counsellorRepository.findById(currentUser.getCounsellor().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Counsellor account not found"));
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
