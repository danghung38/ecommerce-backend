package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.ChangePasswordRequest;
import com.danghung.ecommerce.dto.request.RegisterRequest;
import com.danghung.ecommerce.dto.request.ResetPasswordRequest;
import com.danghung.ecommerce.dto.request.UpdateProfileRequest;
import com.danghung.ecommerce.dto.response.UserResponse;

public interface UserService {
    UserResponse register(RegisterRequest request);

    UserResponse me();

    UserResponse update(UpdateProfileRequest request);

    void changePassword(ChangePasswordRequest request);

    void verifyEmail(String email, String otp);

    void resendVerification(String email);

    void forgotPassword(String email);

    void resetPassword(ResetPasswordRequest request);
}
