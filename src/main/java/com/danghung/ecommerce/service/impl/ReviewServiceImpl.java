package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.ReviewRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.entity.Review;
import com.danghung.ecommerce.exception.*;
import com.danghung.ecommerce.mapper.ReviewMapper;
import com.danghung.ecommerce.repository.*;
import com.danghung.ecommerce.service.itf.ReviewService;
import com.danghung.ecommerce.utils.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReviewServiceImpl implements ReviewService {
    ReviewRepository reviewRepository;
    OrderItemRepository orderItemRepository;
    ReviewMapper reviewMapper;
    CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ReviewResponse create(String orderItemId, ReviewRequest request) {
        var item = orderItemRepository.findForReview(orderItemId, currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_ALLOWED));
        Review review = reviewRepository.findByOrderItem_Id(orderItemId).orElseGet(Review::new);
        if (review.getId() != null && !Boolean.TRUE.equals(review.getDeleted())) {
            throw new AppException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }
        review.setUser(item.getOrder().getUser());
        review.setOrderItem(item);
        review.setDeleted(false);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return reviewMapper.toResponse(reviewRepository.saveAndFlush(review));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String reviewId) {
        getReview(reviewId).setDeleted(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getByProduct(String productId) {
        return reviewRepository.findByProductId(productId).stream().map(reviewMapper::toResponse).toList();
    }

    private Review getReview(String reviewId) {
        return reviewRepository.findByIdAndDeletedFalse(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));
    }
}
