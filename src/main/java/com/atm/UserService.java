package com.atm;

import com.atm.security.SecurityUtils;
import com.atm.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            AccountRepository accountRepository,
            WithdrawalRepository withdrawalRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.withdrawalRepository = withdrawalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        UserEntity user = new UserEntity(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.USER);
        user = userRepository.save(user);
        accountRepository.save(new AccountEntity(user, BigDecimal.valueOf(AtmConfig.DEFAULT_INITIAL_BALANCE)));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        UserEntity user = findUserForAccess(id);
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        UserPrincipal principal = SecurityUtils.currentUser();
        UserEntity user = findUserForAccess(id);
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.role() != null) {
            if (principal.getRole() != Role.ADMIN) {
                throw new AccessDeniedException("Only admin can change roles");
            }
            user.setRole(request.role());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete users");
        }
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getId().equals(id)) {
            throw new IllegalArgumentException("Cannot delete your own account");
        }
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        accountRepository.findByUser_Id(user.getId()).ifPresent(account -> {
            withdrawalRepository.deleteByAccount_Id(account.getId());
            accountRepository.delete(account);
        });
        userRepository.delete(user);
    }

    private UserEntity findUserForAccess(Long id) {
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() == Role.ADMIN || principal.getId().equals(id)) {
            return userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
        }
        throw new AccessDeniedException("Cannot access another user's profile");
    }

    private UserResponse toResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
