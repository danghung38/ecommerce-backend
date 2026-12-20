package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.ReviewRequest;
import com.danghung.ecommerce.dto.response.*;
import java.util.List;

public interface ReviewService {
    ReviewResponse create(String orderItemId, ReviewRequest request);
    void delete(String reviewId);
    List<ReviewResponse> getByProduct(String productId);
}
