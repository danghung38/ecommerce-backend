package com.danghung.ecommerce.service.itf;

import java.util.concurrent.CompletableFuture;

public interface EmailService {
    void sendVerificationEmail(String to, String name, String otp);
    void sendResetPasswordEmail(String to, String name, String resetCode);
    CompletableFuture<Boolean> sendOrderStatusEmail(String to, String name, String message);
}
