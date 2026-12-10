package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderSummaryRequest(@NotEmpty(message = "INVALID_EMPTY")
                                  @Size(max = 100, message = "TOO_MANY_CART_ITEMS")
                                  List<String> cartItemIds,

                                  @NotBlank(message = "INVALID_BLANK")
                                  String addressId,

                                  @NotBlank(message = "INVALID_BLANK")
                                  String carrierId,

                                  String voucherId) {
}
