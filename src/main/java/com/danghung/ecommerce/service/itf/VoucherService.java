package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.entity.Voucher;
import java.math.BigDecimal;
import java.util.List;

public interface VoucherService {
    VoucherResponse create(CreateVoucherRequest request);
    List<VoucherResponse> getAvailable();
    List<VoucherResponse> getAll();
    VoucherResponse update(String voucherId, UpdateVoucherRequest request);
    VoucherResponse updateStatus(String voucherId, UpdateStatusRequest request);
    void delete(String voucherId);
    Calculation calculate(String voucherId, BigDecimal subtotal, boolean forUpdate);

    record Calculation(Voucher voucher, BigDecimal discountAmount) {}
}
