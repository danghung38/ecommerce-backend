package com.danghung.ecommerce.utils;

import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CurrentUserProvider {

    UserRepository userRepository;

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return authentication.getName();
    }

    public User getCurrentUser() {
        String userId = getCurrentUserId();
        User user = userRepository.findById(userId)
                                  .filter(found -> !found.getDeleted())
                                  .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (user.getIsBlocked()) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }
        if (!user.getIsActive()) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_VERIFIED);
        }
        return user;
    }
}