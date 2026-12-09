package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.VoucherPreviewRequest;
import com.danghung.ecommerce.dto.response.VoucherPreviewResponse;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.entity.Voucher;
import com.danghung.ecommerce.enums.DiscountType;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.VoucherMapper;
import com.danghung.ecommerce.repository.VoucherRepository;
import com.danghung.ecommerce.service.itf.VoucherService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VoucherServiceImpl implements VoucherService {
    VoucherRepository voucherRepository;
    VoucherMapper voucherMapper;

    @Override
    @Transactional
    public VoucherResponse create(CreateVoucherRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (voucherRepository.existsByCodeIgnoreCase(code)) {
            throw new AppException(ErrorCode.VOUCHER_CODE_EXISTED);
        }
        if (!request.endAt().isAfter(request.startAt())) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Voucher end time must be after start time");
        }
        if (request.discountType() == DiscountType.PERCENTAGE
                && request.discountValue().compareTo(new BigDecimal("100")) > 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Percentage discount cannot exceed 100");
        }

        Voucher voucher = voucherMapper.toEntity(request);
        voucher.setCode(code);
        if (request.minOrderAmount() == null) voucher.setMinOrderAmount(BigDecimal.ZERO);
        return voucherMapper.toResponse(voucherRepository.save(voucher));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherResponse> getAvailable() {
        return voucherRepository.findAvailable(LocalDateTime.now()).stream()
                .map(voucherMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VoucherPreviewResponse preview(VoucherPreviewRequest request) {
        Calculation calculation = calculate(request.voucherId(), request.orderAmount(), false);
        Voucher voucher = calculation.voucher();
        return VoucherPreviewResponse.builder()
                .voucherId(voucher.getId())
                .code(voucher.getCode())
                .orderAmount(request.orderAmount())
                .discountAmount(calculation.discountAmount())
                .totalAfterDiscount(calculation.totalAfterDiscount())
                .build();
    }

    @Override
    @Transactional
    public Calculation calculate(String voucherId, BigDecimal subtotal, boolean forUpdate) {
        if (voucherId == null) {
            return new Calculation(null, BigDecimal.ZERO, subtotal);
        }
        Voucher voucher = (forUpdate ? voucherRepository.findByIdForUpdate(voucherId)
                : voucherRepository.findByIdAndDeletedFalse(voucherId))
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        if (!Boolean.TRUE.equals(voucher.getIsActive())
                || now.isBefore(voucher.getStartAt())
                || !now.isBefore(voucher.getEndAt())
                || (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit())) {
            throw new AppException(ErrorCode.VOUCHER_NOT_AVAILABLE);
        }
        if (subtotal.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new AppException(ErrorCode.VOUCHER_MIN_ORDER_NOT_MET);
        }

        BigDecimal discount = voucher.getDiscountType() == DiscountType.PERCENTAGE
                ? subtotal.multiply(voucher.getDiscountValue())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                : voucher.getDiscountValue();
        if (voucher.getMaxDiscountAmount() != null) {
            discount = discount.min(voucher.getMaxDiscountAmount());
        }
        discount = discount.min(subtotal);
        return new Calculation(voucher, discount, subtotal.subtract(discount));
    }
}
