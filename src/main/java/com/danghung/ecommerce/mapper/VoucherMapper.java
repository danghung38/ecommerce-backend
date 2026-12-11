package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateVoucherRequest;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.entity.Voucher;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VoucherMapper {
    Voucher toEntity(CreateVoucherRequest request);

    VoucherResponse toResponse(Voucher voucher);

    void update(UpdateVoucherRequest request, @MappingTarget Voucher voucher);
}
