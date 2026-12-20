package com.danghung.ecommerce.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    /*
     * Error Code Convention
     *
     * 1000 - 1099 : Common / Validation
     * 1100 - 1199 : Authentication / Authorization
     * 1200 - 1299 : User
     */

    UNCATEGORIZED_EXCEPTION(1000, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Invalid validation error key", HttpStatus.BAD_REQUEST),
    MIN_INVALID(1002, "Value must be at least {value}", HttpStatus.BAD_REQUEST),
    MAX_INVALID(1003, "Value must be at most {value}", HttpStatus.BAD_REQUEST),
    INVALID_DATA_TYPE(1004, "Invalid data type.", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST(1005, "Invalid request", HttpStatus.BAD_REQUEST),
    INVALID_NULL(1006, "Please do not leave the required information blank", HttpStatus.BAD_REQUEST),
    INVALID_BLANK(1007, "Please do not leave the required information blank", HttpStatus.BAD_REQUEST),
    INVALID_EMPTY(1008, "Please do not leave the required information empty", HttpStatus.BAD_REQUEST),
    CONTENT_TOO_LONG(1009, "The content must not exceed {max} characters", HttpStatus.BAD_REQUEST),
    INVALID_PAGE_NUMBER(1010, "Page number must be at least 1", HttpStatus.BAD_REQUEST),
    INVALID_PAGE_SIZE(1011, "Page size must be between 1 and 100", HttpStatus.BAD_REQUEST),
    INVALID_SORT_FORMAT(1012, "Sort must use the format field:asc or field:desc", HttpStatus.BAD_REQUEST),
    INVALID_SORT_FIELD(1013, "Sort field is not allowed", HttpStatus.BAD_REQUEST),
    INVALID_SORT_DIRECTION(1014, "Sort direction must be asc or desc", HttpStatus.BAD_REQUEST),
    INVALID_FILE_SIZE(1015, "File size must be greater than 0", HttpStatus.BAD_REQUEST),
    INVALID_URL(1016, "Invalid URL", HttpStatus.BAD_REQUEST),
    INVALID_ROLE_ENUM(1017, "Invalid role. Allowed values: ADMIN, USER, SHIPPER", HttpStatus.BAD_REQUEST),
    INVALID_ENUM_VALUE(1018, "Invalid enum value", HttpStatus.BAD_REQUEST),
    INVALID_POSITIVE(1019, "Value must be greater than 0", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND(1020, "Resource not found", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(1021, "HTTP method not allowed", HttpStatus.METHOD_NOT_ALLOWED),
    UNSUPPORTED_MEDIA_TYPE(1022, "Unsupported media type", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    NOT_ACCEPTABLE(1023, "Requested response media type is not available", HttpStatus.NOT_ACCEPTABLE),
    DATA_CONFLICT(1024, "Data conflicts with existing records", HttpStatus.CONFLICT),
    INVALID_NON_NEGATIVE(1025, "Value must be zero or greater", HttpStatus.BAD_REQUEST),

    UNAUTHENTICATED(1100, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1101, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_TOKEN_TYPE(1102, "Invalid token type", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(1104, "Invalid email or password", HttpStatus.UNAUTHORIZED),
    ACCOUNT_BANNED(1105, "Account has been banned", HttpStatus.FORBIDDEN),
    ACCOUNT_NOT_VERIFIED(1106, "Account not verified. Please check your email to verify your account.", HttpStatus.BAD_REQUEST),
    TOO_MANY_REQUESTS(1107, "Too many requests. Please try again later", HttpStatus.TOO_MANY_REQUESTS),
    TURNSTILE_VERIFICATION_FAILED(1108, "Security verification failed. Please try again", HttpStatus.BAD_REQUEST),

    USER_EXISTED(1200, "User existed", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1201, "User not existed", HttpStatus.NOT_FOUND),
    PHONE_EXISTED(1202, "Phone existed", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1203, "email existed", HttpStatus.BAD_REQUEST),
    INVALID_VERIFY_KEY(1204, "verify key not match", HttpStatus.BAD_REQUEST),
    VERIFY_KEY_EXPIRED(1205, "verify key expired", HttpStatus.BAD_REQUEST),
    ALREADY_VERIFIED(1206, "user already verified", HttpStatus.BAD_REQUEST),
    SEND_FAILED(1207, "Send email verify failed", HttpStatus.BAD_REQUEST),
    USER_ALREADY_BANNED(1208, "User is already banned", HttpStatus.BAD_REQUEST),
    USER_NOT_BANNED(1209, "User is not banned", HttpStatus.BAD_REQUEST),
    USER_NOT_VERIFIED(1210, "User is not verified", HttpStatus.BAD_REQUEST),
    USER_NOT_SHIPPER(1211, "User is not a shipper", HttpStatus.FORBIDDEN),
    INVALID_PASSWORD(1214, "Password must be at least {min} characters", HttpStatus.BAD_REQUEST),
    INVALID_NAME(1215, "Name cannot be left blank", HttpStatus.BAD_REQUEST),
    INVALID_PHONE_NUMBER(1216, "Enter correct phone number format", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1217, "Enter correct email format", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD_FORMAT(1218, "Password must contain at least one letter and one number", HttpStatus.BAD_REQUEST),
    USER_ALREADY_HAS_ROLE(1221, "User already has the specified role", HttpStatus.CONFLICT),
    USER_DOES_NOT_HAVE_ROLE(1222, "User does not have the specified role", HttpStatus.BAD_REQUEST),
    USER_MUST_HAVE_AT_LEAST_ONE_ROLE(1223, "User must have at least one role", HttpStatus.BAD_REQUEST),
    PASSWORD_ALREADY_CREATED(1224, "Password has already been created for this account", HttpStatus.CONFLICT),
    PASSWORD_CONFIRMATION_MISMATCH(1225, "Password confirmation does not match", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_CREATED(1226, "Password has not been created for this account", HttpStatus.BAD_REQUEST),
    CURRENT_PASSWORD_INCORRECT(1227, "Current password is incorrect", HttpStatus.BAD_REQUEST),
    NEW_PASSWORD_MUST_BE_DIFFERENT(1228, "New password must be different from the current password", HttpStatus.BAD_REQUEST),

    PRODUCT_UNAVAILABLE(1300, "Product variant is unavailable", HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK(1301, "Some items are unavailable or do not have enough stock", HttpStatus.CONFLICT),
    CART_NOT_FOUND(1302, "Cart not found", HttpStatus.NOT_FOUND),
    CART_ITEM_NOT_FOUND(1303, "Cart item not found", HttpStatus.NOT_FOUND),
    INVALID_CART_SELECTION(1304, "Select distinct items from your own cart", HttpStatus.BAD_REQUEST),
    ADDRESS_NOT_FOUND(1305, "Address not found for the current user", HttpStatus.NOT_FOUND),
    CARRIER_NOT_AVAILABLE(1306, "Carrier is unavailable", HttpStatus.BAD_REQUEST),
    TOO_MANY_CART_ITEMS(1307, "Select at most 100 cart items", HttpStatus.BAD_REQUEST),
    CARRIER_NAME_EXISTED(1308, "Carrier name already exists", HttpStatus.CONFLICT),
    CARRIER_NOT_FOUND(1309, "Carrier not found", HttpStatus.NOT_FOUND),
    ADDRESS_LIMIT_EXCEEDED(1310, "You can save at most 10 addresses", HttpStatus.BAD_REQUEST),
    VOUCHER_NOT_FOUND(1400, "Voucher not found", HttpStatus.NOT_FOUND),
    VOUCHER_NOT_AVAILABLE(1401, "Voucher is inactive, expired or has reached its usage limit", HttpStatus.BAD_REQUEST),
    VOUCHER_MIN_ORDER_NOT_MET(1402, "Order amount does not meet the voucher minimum", HttpStatus.BAD_REQUEST),
    VOUCHER_CODE_EXISTED(1403, "Voucher code already exists", HttpStatus.CONFLICT),
    VOUCHER_ALREADY_USED(1404, "This voucher has already been used; only dates and usage limits can be updated", HttpStatus.CONFLICT),
    VOUCHER_USAGE_LIMIT_INVALID(1405, "Usage limit must not be lower than the number of uses", HttpStatus.BAD_REQUEST),
    ORDER_TOTAL_EXCEEDED(1500, "Order amount exceeds the supported limit", HttpStatus.BAD_REQUEST),
    ORDER_NOT_FOUND(1501, "Order not found", HttpStatus.NOT_FOUND),
    ORDER_STATUS_NOT_MATCH(1502, "Order status does not allow this operation", HttpStatus.BAD_REQUEST),
    ORDER_PRICE_CHANGED(1503, "Order total has changed; refresh the summary before placing the order", HttpStatus.CONFLICT),
    SHIPPER_NOT_AVAILABLE(1504, "Shipper is unavailable or does not have the SHIPPER role", HttpStatus.BAD_REQUEST),
    VERSION_CONFLICT(1505, "This record has changed; reload it before saving again", HttpStatus.CONFLICT),


    CATEGORY_NOT_FOUND(1600, "Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_NAME_EXISTED(1601, "Category name already exists", HttpStatus.CONFLICT),
    PRODUCT_NOT_FOUND(1602, "Product not found", HttpStatus.NOT_FOUND),
    PRODUCT_VARIANT_NOT_FOUND(1603, "Product variant not found", HttpStatus.NOT_FOUND),
    PRODUCT_SKU_EXISTED(1604, "Product variant SKU already exists", HttpStatus.CONFLICT),
    INVENTORY_ALREADY_EXISTS(1605, "Inventory already exists for this product variant", HttpStatus.CONFLICT),
    INVENTORY_NOT_FOUND(1606, "Inventory not found for this product variant", HttpStatus.NOT_FOUND),
    CATEGORY_IN_USE(1607, "Category contains products; move them to another category before deleting", HttpStatus.CONFLICT),
    CATEGORY_HAS_CHILDREN(1608, "Category has child categories; move or delete them first", HttpStatus.CONFLICT),
    INVALID_CATEGORY_PARENT(1609, "A category cannot have itself or its descendant as its parent", HttpStatus.BAD_REQUEST),
    INVALID_PRICE_RANGE(1610, "Maximum price must be greater than or equal to minimum price", HttpStatus.BAD_REQUEST),

    ORDER_RETURN_EXISTED(1701, "Order return already exists", HttpStatus.CONFLICT),
    ORDER_RETURN_NOT_FOUND(1702, "Order return not found", HttpStatus.NOT_FOUND),

    REVIEW_NOT_FOUND(1900, "Review not found", HttpStatus.NOT_FOUND),
    REVIEW_ALREADY_EXISTS(1901, "This purchased item has already been reviewed", HttpStatus.CONFLICT),
    REVIEW_NOT_ALLOWED(1902, "Only items from your delivered orders can be reviewed", HttpStatus.FORBIDDEN),

    FILE_TOO_LARGE(1802, "File size exceeds allowed limit", HttpStatus.PAYLOAD_TOO_LARGE);

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
