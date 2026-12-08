package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.LoginRequest;
import com.danghung.ecommerce.enums.TokenType;
import com.nimbusds.jwt.JWTClaimsSet;
import com.danghung.ecommerce.dto.response.IntrospectResponse;
import com.danghung.ecommerce.dto.response.TokenResponse;

public interface AuthenticationService {
    TokenResponse login(LoginRequest request);
    TokenResponse refresh(String refreshToken);
    void logout(String accessToken, String refreshToken);
    IntrospectResponse introspect(String token);
    JWTClaimsSet verifyToken(String token, TokenType expectedType);
}
