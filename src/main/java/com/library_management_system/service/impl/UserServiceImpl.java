package com.library_management_system.service.impl;

import com.library_management_system.dto.auth.ChangePasswordRequest;
import com.library_management_system.dto.auth.LoginResponse;
import com.library_management_system.dto.auth.RegisterRequest;
import com.library_management_system.dto.common.PageResponse;
import com.library_management_system.dto.reader.ReaderRequest;
import com.library_management_system.dto.reader.ReaderResponse;
import com.library_management_system.entity.Reader;
import com.library_management_system.entity.User;
import com.library_management_system.enums.Role;
import com.library_management_system.enums.UserStatus;
import com.library_management_system.repository.ReaderRepository;
import com.library_management_system.repository.UserRepository;
import com.library_management_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final PasswordEncoder passwordEncoder;

    // ========== Spring Security - UserDetailsService ==========

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        if (user.getStatus() == UserStatus.LOCKED) {
            throw new UsernameNotFoundException("Tài khoản đã bị khóa: " + username);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    // ========== Authentication ==========

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        // BR: Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại");
        }

        // BR: Kiểm tra email đã tồn tại chưa
        if (readerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        // BR: Kiểm tra số điện thoại đã tồn tại chưa
        if (readerRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã được sử dụng");
        }

        // BR: Xác nhận mật khẩu phải khớp
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
        }

        // Tạo User (tài khoản đăng nhập)
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.READER)
                .status(UserStatus.ACTIVE)
                .build();
        user = userRepository.save(user);

        // Tạo Reader (hồ sơ độc giả gắn với User)
        Reader reader = Reader.builder()
                .user(user)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .birthday(request.getBirthday())
                .gender(request.getGender())
                .address(request.getAddress())
                .status(UserStatus.ACTIVE)
                .build();
        readerRepository.save(reader);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));

        // BR: Mật khẩu hiện tại phải đúng
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng");
        }

        // BR: Mật khẩu mới phải khớp xác nhận
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
        }

        // BR: Mật khẩu mới không được trùng mật khẩu cũ
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng với mật khẩu hiện tại");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // ========== Admin quản lý Độc giả ==========

    @Override
    public PageResponse<ReaderResponse> getAllReaders(Pageable pageable) {
        Page<Reader> page = readerRepository.findAll(pageable);
        return buildPageResponse(page);
    }

    @Override
    public ReaderResponse findReaderById(Long id) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy độc giả với ID: " + id));
        return mapToReaderResponse(reader);
    }

    @Override
    @Transactional
    public ReaderResponse updateProfile(Long readerId, ReaderRequest request) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy độc giả với ID: " + readerId));

        // BR: Email mới không được trùng với người khác
        if (!reader.getEmail().equals(request.getEmail())
                && readerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác");
        }

        reader.setFullName(request.getFullName());
        reader.setGender(request.getGender());
        reader.setBirthday(request.getBirthday());
        reader.setPhone(request.getPhone());
        reader.setEmail(request.getEmail());
        reader.setAddress(request.getAddress());
        reader.setStatus(request.getStatus());

        return mapToReaderResponse(readerRepository.save(reader));
    }

    @Override
    @Transactional
    public void lockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        // BR: Không thể khóa tài khoản Admin
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Không thể khóa tài khoản Admin");
        }
        user.setStatus(UserStatus.LOCKED);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void unlockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        // BR: Không thể xóa tài khoản Admin
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Không thể xóa tài khoản Admin");
        }
        userRepository.delete(user);
    }

    // ========== Thông tin cá nhân ==========

    @Override
    public ReaderResponse getMyProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));
        Reader reader = readerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ độc giả"));
        return mapToReaderResponse(reader);
    }

    @Override
    public LoginResponse getCurrentUserInfo(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        Reader reader = readerRepository.findByUserId(user.getId()).orElse(null);

        return LoginResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .status(user.getStatus())
                .fullName(reader != null ? reader.getFullName() : user.getUsername())
                .build();
    }

    // ========== Mapper nội bộ ==========

    private ReaderResponse mapToReaderResponse(Reader reader) {
        return ReaderResponse.builder()
                .id(reader.getId())
                .userId(reader.getUser().getId())
                .username(reader.getUser().getUsername())
                .fullName(reader.getFullName())
                .gender(reader.getGender())
                .birthday(reader.getBirthday())
                .phone(reader.getPhone())
                .email(reader.getEmail())
                .address(reader.getAddress())
                .status(reader.getStatus())
                .createdAt(reader.getCreatedAt())
                .updatedAt(reader.getUpdatedAt())
                .build();
    }

    private PageResponse<ReaderResponse> buildPageResponse(Page<Reader> page) {
        return PageResponse.<ReaderResponse>builder()
                .content(page.getContent().stream().map(this::mapToReaderResponse).toList())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .build();
    }

}
