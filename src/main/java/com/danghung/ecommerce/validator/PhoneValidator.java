package com.danghung.ecommerce.validator;


import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PhoneValidator implements ConstraintValidator<PhoneNumber, String> {

    private static final Pattern VIETNAM_MOBILE = Pattern.compile("(?:0|\\+84)[35789]\\d{8}");

    @Override
    public boolean isValid(String phoneNo, ConstraintValidatorContext context) {
        return phoneNo == null || VIETNAM_MOBILE.matcher(phoneNo).matches();
    }
}
