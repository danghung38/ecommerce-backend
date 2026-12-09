package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.VoucherPreviewRequest;
import com.danghung.ecommerce.dto.response.VoucherPreviewResponse;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.entity.Voucher;
import java.math.BigDecimal;
import java.util.List;

public interface VoucherService {
    VoucherResponse create(CreateVoucherRequest request);
    List<VoucherResponse> getAvailable();
    VoucherPreviewResponse preview(VoucherPreviewRequest request);
    Calculation calculate(String voucherId, BigDecimal subtotal, boolean forUpdate);

    record Calculation(Voucher voucher, BigDecimal discountAmount, BigDecimal totalAfterDiscount) {}
}
