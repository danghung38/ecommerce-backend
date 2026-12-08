package com.danghung.ecommerce.configuration;

import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@ContextConfiguration(classes = SecurityConfigTest.TestController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SecurityConfigTest {
    @Autowired
    MockMvc mvc;

    @MockBean
    CustomJwtDecoder customJwtDecoder;

    @Test
    void missingTokenUsesGlobalAuthenticationResponse() throws Exception {
        mvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(1100))
                .andExpect(jsonPath("$.message").value("Unauthenticated"))
                .andExpect(jsonPath("$.path").value("/users/me"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void invalidBearerUsesGlobalAuthenticationResponse() throws Exception {
        when(customJwtDecoder.decode("invalid")).thenThrow(new BadJwtException("Invalid access token"));
        mvc.perform(get("/users/me").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(1100))
                .andExpect(jsonPath("$.path").value("/users/me"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void missingRoleUsesGlobalAccessDeniedResponse() throws Exception {
        when(customJwtDecoder.decode("user-token")).thenReturn(Jwt.withTokenValue("user-token")
                .header("alg", "HS512").subject("user-id").claim("scope", "ROLE_USER").build());
        mvc.perform(get("/admin-test").header("Authorization", "Bearer user-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(1101))
                .andExpect(jsonPath("$.path").value("/admin-test"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void adminScopeGrantsRoleAccess() throws Exception {
        when(customJwtDecoder.decode("admin-token")).thenReturn(Jwt.withTokenValue("admin-token")
                .header("alg", "HS512").subject("admin-id").claim("scope", "ROLE_ADMIN").build());
        mvc.perform(get("/admin-test").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());
    }

    @Test
    void registrationIsPublicButLogoutRequiresToken() throws Exception {
        mvc.perform(post("/users")).andExpect(status().isOk());
        mvc.perform(post("/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(1100));
    }

    @RestController
    static class TestController {
        @PostMapping("/users")
        public ApiResponse<Void> register() {
            return ApiResponse.<Void>builder().build();
        }

        @GetMapping("/users/me")
        public ApiResponse<Void> me() {
            return ApiResponse.<Void>builder().build();
        }

        @GetMapping("/admin-test")
        @PreAuthorize("hasRole('ADMIN')")
        public ApiResponse<Void> admin() {
            return ApiResponse.<Void>builder().build();
        }
    }
}
