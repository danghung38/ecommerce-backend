package com.danghung.ecommerce.configuration;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SecurityConfig {
    static final String[] PUBLIC_POST_ENDPOINTS = {
        "/users",
        "/auth/login",
        "/auth/refresh",
        "/auth/introspect",
        "/auth/verify-email",
        "/auth/resend-verification",
        "/auth/forgot-password",
        "/auth/reset-password"
    };

    static final String[] API_DOC_ENDPOINTS = {
        "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"
    };

    CustomJwtDecoder customJwtDecoder;

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http, JwtAuthenticationEntryPoint entryPoint) throws Exception {
        return http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(request ->
                        request.requestMatchers(HttpMethod.GET, "/products", "/products/**", "/categories", "/tracking-logs/*")
                                .permitAll()
                                .requestMatchers(HttpMethod.POST, PUBLIC_POST_ENDPOINTS)
                                .permitAll()
                                .requestMatchers(API_DOC_ENDPOINTS)
                                .permitAll()
                                .anyRequest()
                                .authenticated())
                .oauth2ResourceServer(oauth ->
                        oauth.jwt(jwt ->
                                        jwt.decoder(customJwtDecoder)
                                                .jwtAuthenticationConverter(
                                                        jwtAuthenticationConverter()))
                                .authenticationEntryPoint(entryPoint)
                                .accessDeniedHandler(entryPoint))
                .exceptionHandling(exceptions ->
                        exceptions
                                .authenticationEntryPoint(entryPoint)
                                .accessDeniedHandler(entryPoint))
                .build();
    }

    @Bean
    public JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        return new JwtAuthenticationEntryPoint(resolver);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
