package com.ashokit.usermanagementsystem.service.impl;

import com.ashokit.usermanagementsystem.dto.request.ChangePasswordRequest;
import com.ashokit.usermanagementsystem.dto.request.UpdateProfileRequest;
import com.ashokit.usermanagementsystem.dto.response.CounsellorResponse;
import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.exception.DuplicateEmailException;
import com.ashokit.usermanagementsystem.exception.PasswordMismatchException;
import com.ashokit.usermanagementsystem.exception.ResourceNotFoundException;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import com.ashokit.usermanagementsystem.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private CounsellorRepository counsellorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    private Counsellor counsellor;
    private CustomUserDetails currentUser;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(counsellorRepository, passwordEncoder, "./target/test-uploads");

        counsellor = new Counsellor();
        counsellor.setId(1L);
        counsellor.setName("Venkatesh");
        counsellor.setEmail("venkatesh@example.com");
        counsellor.setPhone("9876543210");
        counsellor.setPassword("$2a$10$oldhash");
        counsellor.setStatus(Counsellor.AccountStatus.ACTIVE.name());
        currentUser = new CustomUserDetails(counsellor);
    }

    @Test
    void getCurrentProfile_returnsProfileWithoutPassword() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));

        CounsellorResponse response = userService.getCurrentProfile(currentUser);

        assertEquals("venkatesh@example.com", response.getEmail());
        assertEquals("9876543210", response.getPhone());
        assertEquals(Counsellor.AccountStatus.ACTIVE.name(), response.getStatus());
    }

    @Test
    void getCurrentProfile_notFound_throws() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getCurrentProfile(currentUser));
    }

    @Test
    void updateProfile_updatesFields() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(counsellorRepository.save(any(Counsellor.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setName("Venkatesh Kumar");
        request.setPhone("9123456780");

        CounsellorResponse response = userService.updateProfile(currentUser, request);

        assertEquals("Venkatesh Kumar", response.getName());
        assertEquals("9123456780", response.getPhone());
        verify(counsellorRepository, never()).existsByEmailIgnoreCaseAndIdNot(anyString(), any());
    }

    @Test
    void updateProfile_duplicateEmail_throwsConflict() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(counsellorRepository.existsByEmailIgnoreCaseAndIdNot("other@example.com", 1L)).thenReturn(true);

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("other@example.com");

        assertThrows(DuplicateEmailException.class, () -> userService.updateProfile(currentUser, request));
    }

    @Test
    void updateProfile_sameEmail_allowed() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(counsellorRepository.save(any(Counsellor.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("Venkatesh@Example.com");

        CounsellorResponse response = userService.updateProfile(currentUser, request);
        assertEquals("venkatesh@example.com", response.getEmail());
        verify(counsellorRepository, never()).existsByEmailIgnoreCaseAndIdNot(anyString(), any());
    }

    @Test
    void changePassword_success() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(passwordEncoder.matches("OldPass123", "$2a$10$oldhash")).thenReturn(true);
        when(passwordEncoder.matches("NewPass123", "$2a$10$oldhash")).thenReturn(false);
        when(passwordEncoder.encode("NewPass123")).thenReturn("$2a$10$newhash");
        when(counsellorRepository.save(any(Counsellor.class))).thenAnswer(inv -> inv.getArgument(0));

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPass123");
        request.setNewPassword("NewPass123");
        request.setConfirmPassword("NewPass123");

        userService.changePassword(currentUser, request);

        assertEquals("$2a$10$newhash", counsellor.getPassword());
    }

    @Test
    void changePassword_wrongCurrent_throws() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(passwordEncoder.matches("WrongPass1", "$2a$10$oldhash")).thenReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("WrongPass1");
        request.setNewPassword("NewPass123");
        request.setConfirmPassword("NewPass123");

        assertThrows(PasswordMismatchException.class, () -> userService.changePassword(currentUser, request));
        verify(counsellorRepository, never()).save(any());
    }

    @Test
    void changePassword_reuseCurrent_throws() {
        when(counsellorRepository.findById(1L)).thenReturn(Optional.of(counsellor));
        when(passwordEncoder.matches("SamePass123", "$2a$10$oldhash")).thenReturn(true);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("SamePass123");
        request.setNewPassword("SamePass123");
        request.setConfirmPassword("SamePass123");

        assertThrows(PasswordMismatchException.class, () -> userService.changePassword(currentUser, request));
    }
}
