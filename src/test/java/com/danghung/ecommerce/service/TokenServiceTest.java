package com.danghung.ecommerce.service;

import com.danghung.ecommerce.dto.request.LoginRequest;
import com.danghung.ecommerce.dto.response.TokenResponse;
import com.danghung.ecommerce.entity.Role;
import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.entity.UserRole;
import com.danghung.ecommerce.enums.RoleName;
import com.danghung.ecommerce.enums.TokenType;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.repository.RedisTokenRepository;
import com.danghung.ecommerce.repository.UserRepository;
import com.danghung.ecommerce.repository.UserRoleRepository;
import com.danghung.ecommerce.service.impl.AuthenticationServiceImpl;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TokenServiceTest {
    private final RedisTokenRepository redisTokenRepository = mock(RedisTokenRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final AuthenticationServiceImpl authentication =
            new AuthenticationServiceImpl(userRepository, userRoleRepository, redisTokenRepository, passwordEncoder, currentUserProvider);
    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authentication, "signerKey", "a".repeat(64));
        ReflectionTestUtils.setField(authentication, "accessHours", 1L);
        ReflectionTestUtils.setField(authentication, "refreshHours", 168L);
        user = User.builder().email("user@example.com").password("hash").isActive(true).build();
        user.setId("11111111-1111-1111-1111-111111111111");
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(currentUserProvider.getCurrentUserId()).thenReturn(user.getId());
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);
        when(userRoleRepository.findByUser_Id(user.getId())).thenReturn(List.of(UserRole.builder()
                .user(user).role(Role.builder().name(RoleName.USER).build()).build()));
        when(redisTokenRepository.save(any())).thenAnswer(invocation -> {
            com.danghung.ecommerce.entity.RedisToken token = invocation.getArgument(0);
            when(redisTokenRepository.existsById(token.getId())).thenReturn(true);
            return token;
        });
    }

    @Test
    void loginIssuesTokensAndLogoutRevokesBoth() {
        TokenResponse response = authentication.login(new LoginRequest(user.getEmail(), "password"));
        var access = authentication.verifyToken(response.accessToken(), TokenType.ACCESS);
        assertEquals(user.getId(), access.getSubject());
        assertEquals("ROLE_USER", access.getClaim("scope"));

        authentication.logout(response.accessToken(), response.refreshToken());
        assertThrows(AppException.class, () -> authentication.verifyToken(response.accessToken(), TokenType.ACCESS));
        assertThrows(AppException.class, () -> authentication.verifyToken(response.refreshToken(), TokenType.REFRESH));
    }

    @Test
    void logoutRejectsTokensOwnedByAnotherCurrentUser() {
        TokenResponse response = authentication.login(new LoginRequest(user.getEmail(), "password"));
        when(currentUserProvider.getCurrentUserId()).thenReturn("another-user-id");

        assertThrows(AppException.class, () -> authentication.logout(response.accessToken(), response.refreshToken()));
        verify(redisTokenRepository, never()).save(any());
    }

    @Test
    void refreshRotatesTokenAndRejectsRefreshAsAccess() {
        TokenResponse initial = authentication.login(new LoginRequest(user.getEmail(), "password"));
        assertThrows(AppException.class, () -> authentication.verifyToken(initial.refreshToken(), TokenType.ACCESS));

        TokenResponse refreshed = authentication.refresh(initial.refreshToken());
        assertNotEquals(initial.refreshToken(), refreshed.refreshToken());
        assertEquals(user.getId(), authentication.verifyToken(refreshed.accessToken(), TokenType.ACCESS).getSubject());
        assertThrows(AppException.class, () -> authentication.verifyToken(initial.refreshToken(), TokenType.REFRESH));
    }
}
