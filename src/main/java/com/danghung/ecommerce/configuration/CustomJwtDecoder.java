package com.danghung.ecommerce.configuration;

import com.danghung.ecommerce.service.itf.AuthenticationService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomJwtDecoder implements JwtDecoder {
    AuthenticationService authenticationService;

    @NonFinal
    @Value("${jwt.signerKey}")
    String signerKey;

    @NonFinal
    NimbusJwtDecoder nimbusJwtDecoder;

    @PostConstruct
    void init() {
        byte[] key = signerKey.getBytes(StandardCharsets.UTF_8);
        if (key.length < 64) {
            throw new IllegalArgumentException("JWT_KEY must contain at least 64 UTF-8 bytes for HS512");
        }
        nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key, "HmacSHA512"))
                .macAlgorithm(MacAlgorithm.HS512).build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        if (!authenticationService.introspect(token).valid()) {
            throw new BadJwtException("Invalid access token");
        }
        return nimbusJwtDecoder.decode(token);
    }
}
