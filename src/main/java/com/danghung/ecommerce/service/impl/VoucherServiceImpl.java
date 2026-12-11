package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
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
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('ADMIN')")
    public VoucherResponse create(CreateVoucherRequest request) {
        if (voucherRepository.existsByCodeIgnoreCase(request.code())) {
            throw new AppException(ErrorCode.VOUCHER_CODE_EXISTED);
        }
        validateVoucher(request.discountType(), request.discountValue(), request.startAt(), request.endAt());

        Voucher voucher = voucherMapper.toEntity(request);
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
    @PreAuthorize("hasRole('ADMIN')")
    public List<VoucherResponse> getAll() {
        return voucherRepository.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .map(voucherMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public VoucherResponse update(String voucherId, UpdateVoucherRequest request) {
        Voucher voucher = getVoucherForUpdate(voucherId);
        if (voucher.getUsedCount() > 0
                && (!voucher.getCode().equalsIgnoreCase(request.code())
                    || voucher.getDiscountType() != request.discountType()
                    || !sameAmount(voucher.getDiscountValue(), request.discountValue())
                    || !sameAmount(voucher.getMinOrderAmount(), request.minOrderAmount())
                    || !sameAmount(voucher.getMaxDiscountAmount(), request.maxDiscountAmount()))) {
            throw new AppException(ErrorCode.VOUCHER_ALREADY_USED);
        }
        validateVoucher(request.discountType(), request.discountValue(), request.startAt(), request.endAt());
        if (request.usageLimit() != null && request.usageLimit() < voucher.getUsedCount()) {
            throw new AppException(ErrorCode.VOUCHER_USAGE_LIMIT_INVALID);
        }
        if (voucherRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), voucherId)) {
            throw new AppException(ErrorCode.VOUCHER_CODE_EXISTED);
        }
        voucherMapper.update(request, voucher);
        return voucherMapper.toResponse(voucher);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public VoucherResponse updateStatus(String voucherId, UpdateStatusRequest request) {
        Voucher voucher = getVoucherForUpdate(voucherId);
        voucher.setIsActive(request.isActive());
        return voucherMapper.toResponse(voucher);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String voucherId) {
        Voucher voucher = getVoucherForUpdate(voucherId);
        voucher.setDeleted(true);
        voucher.setIsActive(false);
    }

    @Override
    @Transactional
    public Calculation calculate(String voucherId, BigDecimal subtotal, boolean forUpdate) {
        if (voucherId == null) {
            return new Calculation(null, BigDecimal.ZERO);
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
        return new Calculation(voucher, discount);
    }

    private Voucher getVoucherForUpdate(String voucherId) {
        return voucherRepository.findByIdForUpdate(voucherId)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));
    }

    private void validateVoucher(DiscountType type, BigDecimal value, LocalDateTime startAt, LocalDateTime endAt) {
        if (!endAt.isAfter(startAt)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Voucher end time must be after start time");
        }
        if (type == DiscountType.PERCENTAGE && value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Percentage discount cannot exceed 100");
        }
    }

    private boolean sameAmount(BigDecimal first, BigDecimal second) {
        return first == null ? second == null : second != null && first.compareTo(second) == 0;
    }
}
