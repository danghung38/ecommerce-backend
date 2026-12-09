package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.LoginRequest;
import com.danghung.ecommerce.dto.response.IntrospectResponse;
import com.danghung.ecommerce.dto.response.TokenResponse;
import com.danghung.ecommerce.entity.RedisToken;
import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.enums.RoleName;
import com.danghung.ecommerce.enums.TokenType;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.repository.RedisTokenRepository;
import com.danghung.ecommerce.repository.UserRepository;
import com.danghung.ecommerce.repository.UserRoleRepository;
import com.danghung.ecommerce.service.itf.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements AuthenticationService {
    UserRepository userRepository;
    UserRoleRepository userRoleRepository;
    RedisTokenRepository redisTokenRepository;
    PasswordEncoder passwordEncoder;
    CurrentUserProvider currentUserProvider;

    @NonFinal
    @Value("${jwt.signerKey}")
    String signerKey;

    @NonFinal
    @Value("${jwt.valid-duration}")
    long accessHours;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    long refreshHours;

    @Override
    public TokenResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();

        User user =
                userRepository
                        .findByEmailIgnoreCase(identifier)
                        .or(() -> userRepository.findByPhone(identifier))
                        .filter(found -> !Boolean.TRUE.equals(found.getDeleted()))
                        .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), user.getPassword()))
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);

        checkAccount(user);

        Set<RoleName> roles =
                userRoleRepository.findByUser_Id(user.getId()).stream()
                        .filter(link -> !Boolean.TRUE.equals(link.getDeleted())
                                && !Boolean.TRUE.equals(link.getRole().getDeleted()))
                        .map(link -> link.getRole().getName())
                        .collect(Collectors.toSet());

        return TokenResponse.builder()
                .accessToken(generateToken(user, roles, TokenType.ACCESS))
                .refreshToken(generateToken(user, roles, TokenType.REFRESH))
                .build();
    }

    @Override
    public TokenResponse refresh(String refreshToken) {
        JWTClaimsSet claims = verifyToken(refreshToken, TokenType.REFRESH);
        User user =
                userRepository
                        .findById(claims.getSubject())
                        .filter(found -> !Boolean.TRUE.equals(found.getDeleted()))
                        .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        checkAccount(user);
        blacklist(claims);
        Set<RoleName> roles =
                userRoleRepository.findByUser_Id(user.getId()).stream()
                        .filter(link -> !Boolean.TRUE.equals(link.getDeleted())
                                && !Boolean.TRUE.equals(link.getRole().getDeleted()))
                        .map(link -> link.getRole().getName())
                        .collect(Collectors.toSet());
        return TokenResponse.builder()
                .accessToken(generateToken(user, roles, TokenType.ACCESS))
                .refreshToken(generateToken(user, roles, TokenType.REFRESH))
                .build();
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        String userId = currentUserProvider.getCurrentUserId();
        JWTClaimsSet access = verifyToken(accessToken, TokenType.ACCESS);
        JWTClaimsSet refresh = verifyToken(refreshToken, TokenType.REFRESH);
        if (!userId.equals(access.getSubject()) || !userId.equals(refresh.getSubject()))
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        blacklist(access);
        blacklist(refresh);
    }

    @Override
    public IntrospectResponse introspect(String token) {
        try {
            JWTClaimsSet claims = verifyToken(token, TokenType.ACCESS);
            User user = userRepository.findById(claims.getSubject()).orElse(null);
            return new IntrospectResponse(
                    user != null
                            && !Boolean.TRUE.equals(user.getDeleted())
                            && Boolean.TRUE.equals(user.getIsActive())
                            && !Boolean.TRUE.equals(user.getIsBlocked()));
        } catch (AppException ex) {
            return new IntrospectResponse(false);
        }
    }

    private void checkAccount(User user) {
        if (Boolean.TRUE.equals(user.getIsBlocked())) throw new AppException(ErrorCode.ACCOUNT_BANNED);
        if (!Boolean.TRUE.equals(user.getIsActive())) throw new AppException(ErrorCode.ACCOUNT_NOT_VERIFIED);
    }

    private String generateToken(User user, Set<RoleName> roles, TokenType type) {
        Instant now = Instant.now();
        long hours = type == TokenType.ACCESS ? accessHours : refreshHours;
        String scope =
                type == TokenType.ACCESS
                        ? roles.stream()
                                .map(role -> "ROLE_" + role.name())
                                .sorted()
                                .collect(Collectors.joining(" "))
                        : "";
        JWTClaimsSet claims =
                new JWTClaimsSet.Builder()
                        .subject(user.getId())
                        .issuer("ecommerce")
                        .issueTime(Date.from(now))
                        .expirationTime(Date.from(now.plus(Duration.ofHours(hours))))
                        .jwtID(UUID.randomUUID().toString())
                        .claim("token_type", type.name())
                        .claim("scope", scope)
                        .build();
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), claims);
            jwt.sign(new MACSigner(signerKey.getBytes(StandardCharsets.UTF_8)));
            return jwt.serialize();
        } catch (JOSEException ex) {
            log.error("Could not sign JWT", ex);
            throw new IllegalStateException("Could not sign JWT", ex);
        }
    }

    @Override
    public JWTClaimsSet verifyToken(String token, TokenType expectedType) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS512.equals(jwt.getHeader().getAlgorithm())
                    || !jwt.verify(new MACVerifier(signerKey.getBytes(StandardCharsets.UTF_8)))) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            if (!"ecommerce".equals(claims.getIssuer())
                    || claims.getSubject() == null
                    || claims.getExpirationTime() == null
                    || !claims.getExpirationTime().after(new Date())
                    || claims.getJWTID() == null
                    || redisTokenRepository.existsById(claims.getJWTID())) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            if (!expectedType.name().equals(claims.getStringClaim("token_type"))) {
                throw new AppException(ErrorCode.INVALID_TOKEN_TYPE);
            }
            return claims;
        } catch (ParseException | JOSEException | IllegalArgumentException ex) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    private void blacklist(JWTClaimsSet claims) {
        long ttl =
                Duration.between(Instant.now(), claims.getExpirationTime().toInstant())
                        .getSeconds();
        if (ttl > 0) {
            redisTokenRepository.save(RedisToken.builder().id(claims.getJWTID()).ttl(ttl).build());
        }
    }
}
