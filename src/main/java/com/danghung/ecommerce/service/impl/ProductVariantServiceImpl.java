package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateProductVariantMediaRequest;
import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.enums.MediaType;
import com.danghung.ecommerce.entity.Inventory;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.entity.ProductVariantMedia;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductVariantMapper;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.repository.ProductVariantMediaRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.service.itf.ProductVariantService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import static com.danghung.ecommerce.utils.VersionUtil.checkVersion;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductVariantServiceImpl implements ProductVariantService {
    ProductRepository productRepository;
    ProductVariantRepository productVariantRepository;
    ProductVariantMediaRepository productVariantMediaRepository;
    InventoryRepository inventoryRepository;
    ProductVariantMapper productVariantMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductVariantResponse create(String productId, CreateProductVariantRequest request) {
        if (productVariantRepository.existsBySku(request.sku())) {
            throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
        }
        Product product = productRepository.findByIdForUpdate(productId)
                                           .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductVariant variant = productVariantMapper.toVariantEntity(request);
        variant.setProduct(product);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        List<ProductVariantMedia> mediaItems = saveMedia(savedVariant, request.media());

        inventoryRepository.save(Inventory.builder()
                                          .productVariant(savedVariant)
                                          .quantityInStock(request.initialStock())
                                          .build());
        return productVariantMapper.toVariantResponse(savedVariant, mediaItems, request.initialStock());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductVariantResponse> getAll(String productId) {
        productRepository.findByIdAndDeletedFalse(productId)
                         .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return getResponses(productVariantRepository.findByProductId(productId, false));
    }



    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getResponses(List<ProductVariant> variants) {
        if (variants.isEmpty()) {
            return List.of();
        }

        List<String> variantIds = variants.stream().map(ProductVariant::getId).toList();
        Map<String, List<ProductVariantMedia>> mediaByVariant = productVariantMediaRepository
                .findByVariantIds(variantIds).stream()
                .collect(Collectors.groupingBy(media -> media.getProductVariant().getId()));

        Map<String, Integer> stockByVariant = inventoryRepository
                .findByProductVariant_IdIn(variantIds).stream()
                .collect(Collectors.toMap(inventory -> inventory.getProductVariant().getId(), Inventory::getQuantityInStock));

        return variants.stream()
                       .map(variant ->
                               productVariantMapper.toVariantResponse(variant,
                                        mediaByVariant.getOrDefault(variant.getId(), List.of()),
                                        stockByVariant.getOrDefault(variant.getId(), 0)))
                       .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductVariantResponse update(String variantId, UpdateProductVariantRequest request) {
        ProductVariant variant = getVariant(variantId);
        checkVersion(request.version(), variant.getVersion());
        if (productVariantRepository.existsBySkuAndIdNot(request.sku(), variantId)) {
            throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
        }
        productVariantMapper.update(request, variant);
        List<ProductVariantMedia> media = productVariantMediaRepository.findByVariantIds(List.of(variantId));
        if (request.media() != null) {
            media.forEach(item -> item.setDeleted(true));
            media = saveMedia(variant, request.media());
            variant.setUpdatedAt(java.time.LocalDateTime.now());
        }
        productVariantRepository.flush();
        return toResponse(variant, media);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductVariantResponse updateStatus(String variantId, UpdateStatusRequest request) {
        ProductVariant variant = getVariant(variantId);
        checkVersion(request.version(), variant.getVersion());
        variant.setIsActive(request.isActive());
        productVariantRepository.flush();
        return toResponse(variant, productVariantMediaRepository.findByVariantIds(List.of(variantId)));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String variantId, Long version) {
        ProductVariant variant = getVariant(variantId);
        checkVersion(version, variant.getVersion());
        variant.softDelete();
    }

    private ProductVariant getVariant(String variantId) {
        return productVariantRepository.findByIdAndDeletedFalse(variantId)
                                       .filter(variant -> !Boolean.TRUE.equals(variant.getProduct().getDeleted()))
                                       .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));
    }

    private List<ProductVariantMedia> saveMedia(ProductVariant variant, List<CreateProductVariantMediaRequest> requests) {
        List<ProductVariantMedia> media = requests.stream().map(productVariantMapper::toMediaEntity).toList();
        for (int index = 0; index < media.size(); index++) {
            ProductVariantMedia item = media.get(index);
            item.setProductVariant(variant);
            if (item.getSortOrder() == null) {
                item.setSortOrder(index);
            }
        }
        return productVariantMediaRepository.saveAll(media);
    }

    private ProductVariantResponse toResponse(ProductVariant variant, List<ProductVariantMedia> media) {
        int stock = inventoryRepository.findByProductVariant_Id(variant.getId())
                                       .map(Inventory::getQuantityInStock).orElse(0);
        return productVariantMapper.toVariantResponse(variant, media, stock);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> getThumbnailUrls(List<String> variantIds) {
        if (variantIds.isEmpty()) return Map.of();
        return productVariantMediaRepository.findByVariantIds(variantIds).stream()
                                            .filter(media -> media.getMediaType() == MediaType.IMAGE)
                                            .collect(Collectors.toMap(media -> media.getProductVariant().getId(),
                                                    media -> productVariantMapper.toMediaResponse(media).mediaUrl(), (first, ignored) -> first));
    }
}
