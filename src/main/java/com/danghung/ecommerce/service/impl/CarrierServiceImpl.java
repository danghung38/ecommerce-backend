package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.entity.Address;
import com.danghung.ecommerce.entity.Carrier;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CarrierMapper;
import com.danghung.ecommerce.repository.CarrierRepository;
import com.danghung.ecommerce.service.itf.CarrierService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import static com.danghung.ecommerce.utils.VersionUtil.checkVersion;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CarrierServiceImpl implements CarrierService {
    CarrierRepository carrierRepository;
    CarrierMapper carrierMapper;

    @Value("${app.shipping.origin-province}")
    @NonFinal
    String originProvince;

    @Override
    @Transactional(readOnly = true)
    public Carrier selectCarrier(Address address, long totalWeightGram) {
        List<Carrier> activeCarriers = carrierRepository.findAllNotDeleted(true);

        Comparator<Carrier> optimalCarrierComparator = Comparator.comparing((Carrier carrier) -> calculateShippingFee(carrier, address, totalWeightGram))
                                                                 .thenComparing(Carrier::getEstimatedDays);

        return activeCarriers.stream()
                             .min(optimalCarrierComparator)
                             .orElseThrow(() -> new AppException(ErrorCode.CARRIER_NOT_AVAILABLE));
    }

    @Override
    public BigDecimal calculateShippingFee(Carrier carrier, Address address, long totalWeightGram) {
        long extraKg = Math.max(0, (totalWeightGram - 1) / 1000);
        BigDecimal provinceFee = normalizeProvince(originProvince).equalsIgnoreCase(normalizeProvince(address.getProvince())) ? BigDecimal.ZERO : carrier.getInterProvinceFee();
        return carrier.getBaseFee().add(provinceFee).add(carrier.getExtraKgFee().multiply(BigDecimal.valueOf(extraKg)));
    }

    private String normalizeProvince(String province) {
        return province.trim().replaceFirst("(?iu)^(tỉnh|thành phố|tp\\.?)\\s*", "").trim();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse create(CarrierRequest request) {
        Carrier carrier = carrierRepository.findByNameIgnoreCase(request.name()).orElseGet(Carrier::new);
        if (carrier.getId() != null && !Boolean.TRUE.equals(carrier.getDeleted())) {
            throw new AppException(ErrorCode.CARRIER_NAME_EXISTED);
        }
        carrierMapper.update(request, carrier);
        carrier.setDeleted(false);
        carrier.setIsActive(true);
        return carrierMapper.toResponse(carrierRepository.saveAndFlush(carrier));
    }


    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CarrierResponse> getAll() {
        return carrierRepository.findAllNotDeleted(false).stream().map(carrierMapper::toResponse).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse update(String carrierId, CarrierRequest request) {
        Carrier carrier = getCarrier(carrierId);
        checkVersion(request.version(), carrier.getVersion());
        if (carrierRepository.existsByNameIgnoreCaseAndIdNot(request.name(), carrierId)) {
            throw new AppException(ErrorCode.CARRIER_NAME_EXISTED);
        }
        carrierMapper.update(request, carrier);
        return carrierMapper.toResponse(carrierRepository.saveAndFlush(carrier));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse updateStatus(String carrierId, UpdateStatusRequest request) {
        Carrier carrier = getCarrier(carrierId);
        checkVersion(request.version(), carrier.getVersion());
        carrier.setIsActive(request.isActive());
        return carrierMapper.toResponse(carrierRepository.saveAndFlush(carrier));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String carrierId, Long version) {
        Carrier carrier = getCarrier(carrierId);
        checkVersion(version, carrier.getVersion());
        carrier.setDeleted(true);
    }

    private Carrier getCarrier(String carrierId) {
        return carrierRepository.findByIdAndDeletedFalse(carrierId)
                                .orElseThrow(() -> new AppException(ErrorCode.CARRIER_NOT_FOUND));
    }
}
