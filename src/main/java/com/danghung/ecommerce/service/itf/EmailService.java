package com.danghung.ecommerce.service.itf;

public interface EmailService {
    void sendVerificationEmail(String to, String name, String otp);
    void sendResetPasswordEmail(String to, String name, String resetCode);
    void sendOrderStatusEmail(String to, String name, String message);
}
