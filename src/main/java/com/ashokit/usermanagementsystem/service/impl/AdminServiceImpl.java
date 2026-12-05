package com.ashokit.usermanagementsystem.service.impl;

import com.ashokit.usermanagementsystem.dto.request.AdminCreateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminResetPasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.AdminUpdateCounsellorRequest;
import com.ashokit.usermanagementsystem.dto.response.AdminDashboardResponse;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.dto.response.PageResponse;
import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.exception.DuplicateEmailException;
import com.ashokit.usermanagementsystem.exception.PasswordMismatchException;
import com.ashokit.usermanagementsystem.exception.ResourceNotFoundException;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import com.ashokit.usermanagementsystem.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int RECENT_REGISTRATIONS_LIMIT = 5;

    private final CounsellorRepository counsellorRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(CounsellorRepository counsellorRepository,
                            PasswordEncoder passwordEncoder) {
        this.counsellorRepository = counsellorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CounsellorResponse> searchCounsellors(String search, String status, String role,
                                                            int page, int size, String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Sort sorting = parseSort(sort);
        Pageable pageable = PageRequest.of(safePage, safeSize, sorting);

        Page<Counsellor> result = counsellorRepository.search(
                blankToNull(search), blankToNull(status), blankToNull(role), pageable);

        return PageResponse.from(result.map(CounsellorResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public CounsellorResponse getCounsellor(Long id) {
        return CounsellorResponse.from(loadCounsellor(id));
    }

    @Override
    @Transactional
    public CounsellorResponse createCounsellor(AdminCreateCounsellorRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (counsellorRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An account with this email address already exists");
        }

        Counsellor counsellor = new Counsellor();
        counsellor.setName(request.getName().trim());
        counsellor.setEmail(email);
        counsellor.setPhone(request.getPhone().trim());
        counsellor.setPassword(passwordEncoder.encode(request.getPassword()));
        counsellor.setRole(normalizeRole(request.getRole()));
        counsellor.setStatus(Counsellor.AccountStatus.ACTIVE.name());

        Counsellor saved = counsellorRepository.save(counsellor);
        log.info("Admin created counsellor account id={} email={}", saved.getId(), saved.getEmail());
        return CounsellorResponse.from(saved);
    }

    @Override
    @Transactional
    public CounsellorResponse updateCounsellor(Long id, AdminUpdateCounsellorRequest request,
                                               CustomUserDetails currentUser) {
        Counsellor counsellor = loadCounsellor(id);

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
        if (request.getRole() != null && !request.getRole().isBlank()) {
            counsellor.setRole(normalizeRole(request.getRole()));
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            counsellor.setStatus(request.getStatus().trim().toUpperCase(Locale.ROOT));
        }

        // Safety guard: an admin cannot demote or disable their own account
        if (counsellor.getId().equals(currentUser.getCounsellor().getId())) {
            if (!Counsellor.UserRole.ADMIN.name().equalsIgnoreCase(counsellor.getRole())
                    || !Counsellor.AccountStatus.ACTIVE.name().equalsIgnoreCase(counsellor.getStatus())) {
                throw new IllegalArgumentException("You cannot change your own role or deactivate your own account");
            }
        }

        Counsellor saved = counsellorRepository.save(counsellor);
        log.info("Admin updated counsellor account id={}", saved.getId());
        return CounsellorResponse.from(saved);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, AdminResetPasswordRequest request) {
        Counsellor counsellor = loadCounsellor(id);
        counsellor.setPassword(passwordEncoder.encode(request.getNewPassword()));
        counsellorRepository.save(counsellor);
        log.info("Admin reset password for counsellor id={}", counsellor.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStats() {
        long total = counsellorRepository.count();
        long active = counsellorRepository.countByStatusIgnoreCase(Counsellor.AccountStatus.ACTIVE.name());
        long disabled = counsellorRepository.countByStatusIgnoreCase(Counsellor.AccountStatus.DISABLED.name());
        long admins = counsellorRepository.countByRoleIgnoreCase(Counsellor.UserRole.ADMIN.name());
        long counsellors = counsellorRepository.countByRoleIgnoreCase(Counsellor.UserRole.COUNSELLOR.name());

        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        long newThisMonth = counsellorRepository.countByCreatedAtAfter(monthStart);

        List<CounsellorResponse> recent = counsellorRepository
                .findAll(PageRequest.of(0, RECENT_REGISTRATIONS_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent().stream().map(CounsellorResponse::from).toList();

        AdminDashboardResponse stats = new AdminDashboardResponse();
        stats.setTotalUsers(total);
        stats.setActiveUsers(active);
        stats.setDisabledUsers(disabled);
        stats.setTotalAdmins(admins);
        stats.setTotalCounsellors(counsellors);
        stats.setNewThisMonth(newThisMonth);
        stats.setRecentRegistrations(recent);
        return stats;
    }

    private Counsellor loadCounsellor(Long id) {
        return counsellorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Counsellor account not found"));
    }

    private static String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return Counsellor.UserRole.COUNSELLOR.name();
        }
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        for (Counsellor.UserRole r : Counsellor.UserRole.values()) {
            if (r.name().equals(normalized)) {
                return r.name();
            }
        }
        throw new IllegalArgumentException("Invalid role: " + role);
    }

    private static Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return switch (property) {
            case "name" -> Sort.by(direction, "name");
            case "email" -> Sort.by(direction, "email");
            case "status" -> Sort.by(direction, "status");
            case "role" -> Sort.by(direction, "role");
            case "lastLoginAt" -> Sort.by(direction, "lastLoginAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
