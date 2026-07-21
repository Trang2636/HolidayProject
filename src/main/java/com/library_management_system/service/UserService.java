package com.library_management_system.service;

import com.library_management_system.dto.auth.ChangePasswordRequest;
import com.library_management_system.dto.auth.LoginResponse;
import com.library_management_system.dto.auth.RegisterRequest;
import com.library_management_system.dto.common.PageResponse;
import com.library_management_system.dto.reader.ReaderRequest;
import com.library_management_system.dto.reader.ReaderResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    // --- Authentication ---
    void register(RegisterRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    // --- Admin quản lý tài khoản ---
    PageResponse<ReaderResponse> getAllReaders(Pageable pageable);

    ReaderResponse findReaderById(Long id);

    ReaderResponse updateProfile(Long readerId, ReaderRequest request);

    void lockUser(Long userId);

    void unlockUser(Long userId);

    void deleteUser(Long userId);

    // --- Thông tin cá nhân ---
    ReaderResponse getMyProfile(String username);

    LoginResponse getCurrentUserInfo(String username);

}
