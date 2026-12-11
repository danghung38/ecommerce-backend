package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.ChangePasswordRequest;
import com.danghung.ecommerce.dto.request.RegisterRequest;
import com.danghung.ecommerce.dto.request.ResetPasswordRequest;
import com.danghung.ecommerce.dto.request.UpdateProfileRequest;
import com.danghung.ecommerce.dto.response.UserResponse;
import com.danghung.ecommerce.entity.RedisVerificationToken;
import com.danghung.ecommerce.entity.Role;
import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.entity.UserRole;
import com.danghung.ecommerce.enums.RoleName;
import com.danghung.ecommerce.enums.VerifyType;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.UserMapper;
import com.danghung.ecommerce.repository.RedisVerificationTokenRepository;
import com.danghung.ecommerce.repository.RoleRepository;
import com.danghung.ecommerce.repository.UserRepository;
import com.danghung.ecommerce.repository.UserRoleRepository;
import com.danghung.ecommerce.service.itf.EmailService;
import com.danghung.ecommerce.service.itf.UserService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.security.SecureRandom;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {
    static final long OTP_TTL_SECONDS = 30 * 60;
    static final SecureRandom RANDOM = new SecureRandom();
    UserRepository userRepository;
    RoleRepository roleRepository;
    UserRoleRepository userRoleRepository;
    PasswordEncoder passwordEncoder;
    CurrentUserProvider currentUserProvider;
    UserMapper userMapper;
    RedisVerificationTokenRepository redisVerificationTokenRepository;
    EmailService emailService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        if (userRepository.existsByPhone(request.phone())) {
            throw new AppException(ErrorCode.PHONE_EXISTED);
        }

        Role role = roleRepository.findByName(RoleName.USER)
                        .orElseThrow(() -> new IllegalStateException("USER role is missing from database"));
        User user = userMapper.toUser(request);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);
        userRoleRepository.save(UserRole.builder()
                                        .user(savedUser)
                                        .role(role)
                                        .build());
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("User {} registered successfully", savedUser.getId());
                try {
                    sendVerification(savedUser, VerifyType.REGISTER);
                } catch (Exception ex) {
                    log.error("Could not send verification for user {}", savedUser.getId(), ex);
                }
            }
        });

        return userMapper.toResponse(savedUser, Set.of(RoleName.USER));
    }

    @Override
    public UserResponse me() {
        User user = currentUserProvider.getCurrentUser();
        return userMapper.toResponse(user, userRoleRepository.findActiveRoleNames(user.getId()));
    }

    @Override
    @Transactional
    public UserResponse update(UpdateProfileRequest request) {
        User user = currentUserProvider.getCurrentUser();
        userMapper.update(request, user);

        return userMapper.toResponse(user, userRoleRepository.findActiveRoleNames(user.getId()));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = currentUserProvider.getCurrentUser();
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.CURRENT_PASSWORD_INCORRECT);
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.NEW_PASSWORD_MUST_BE_DIFFERENT);
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    @Override
    @Transactional
    public void verifyEmail(String email, String otp) {
        User user = byEmail(email);
        if (user.getIsActive()) {
            throw new AppException(ErrorCode.ALREADY_VERIFIED);
        }
        consumeVerification(user, VerifyType.REGISTER, otp);
        user.setIsActive(true);
    }

    @Override
    public void resendVerification(String email) {
        User user = byEmail(email);
        if (user.getIsActive()) {
            throw new AppException(ErrorCode.ALREADY_VERIFIED);
        }
        sendVerification(user, VerifyType.REGISTER);
        log.info("Resent verification code to user {}", user.getId());
    }

    @Override
    public void forgotPassword(String email) {
        userRepository
                .findByEmailIgnoreCase(email.trim())
                .filter(user -> !user.getDeleted() && user.getIsActive() && !user.getIsBlocked())
                .ifPresent(user -> sendVerification(user, VerifyType.RESET_PASSWORD));
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = byEmail(request.email());
        if (user.getIsBlocked()) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }
        if (!user.getIsActive()) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_VERIFIED);
        }
        consumeVerification(user, VerifyType.RESET_PASSWORD, request.otp());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    private User byEmail(String email) {
        return userRepository
                .findByEmailIgnoreCase(email.trim())
                .filter(user -> !user.getDeleted())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private void sendVerification(User user, VerifyType type) {
        redisVerificationTokenRepository.deleteAll(
                redisVerificationTokenRepository.findByUserIdAndVerifyType(user.getId(), type));
        String otp = String.format("%08d", RANDOM.nextInt(100_000_000));
        redisVerificationTokenRepository.save(
                RedisVerificationToken.builder()
                        .secretKey(user.getId() + ":" + type + ":" + otp)
                        .userId(user.getId())
                        .verifyType(type)
                        .ttl(OTP_TTL_SECONDS)
                        .build());

        if (type == VerifyType.REGISTER) {
            emailService.sendVerificationEmail(user.getEmail(), user.getFullName(), otp);
        } else {
            emailService.sendResetPasswordEmail(user.getEmail(), user.getFullName(), otp);
        }
    }

    private void consumeVerification(User user, VerifyType type, String otp) {
        RedisVerificationToken token =
                redisVerificationTokenRepository
                        .findById(user.getId() + ":" + type + ":" + otp)
                        .orElseThrow(() -> new AppException(ErrorCode.INVALID_VERIFY_KEY));
        redisVerificationTokenRepository.delete(token);
    }
}
