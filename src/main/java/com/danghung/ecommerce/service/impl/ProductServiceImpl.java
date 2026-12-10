package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.Category;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.entity.ProductVariantMedia;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductMapper;
import com.danghung.ecommerce.mapper.ProductVariantMapper;
import com.danghung.ecommerce.repository.CategoryRepository;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.repository.ProductVariantMediaRepository;
import com.danghung.ecommerce.service.itf.ProductService;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductServiceImpl implements ProductService {
    CategoryRepository categoryRepository;
    InventoryRepository inventoryRepository;
    ProductRepository productRepository;
    ProductVariantRepository productVariantRepository;
    ProductVariantMediaRepository productVariantMediaRepository;
    ProductMapper productMapper;
    ProductVariantMapper productVariantMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(CreateProductRequest request) {
        Category category = categoryRepository.findByIdAndDeletedFalse(request.categoryId())
                .filter(Category::getIsActive)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getAll(Pageable pageable) {
        Page<Product> page = productRepository.findByDeletedFalseAndIsActiveTrue(pageable);
        List<String> productIds = page.getContent().stream().map(Product::getId).toList();
        Map<String, ProductVariant> cheapestVariants = productIds.isEmpty()
                ? Map.of()
                : productVariantRepository
                        .findActiveByProductIds(productIds)
                        .stream()
                        .collect(Collectors.toMap(
                                variant -> variant.getProduct().getId(),
                                Function.identity(),
                                (first, ignored) -> first));
        Map<String, Integer> stockByVariantId = getStockByVariantId(List.copyOf(cheapestVariants.values()));

        List<ProductSummaryResponse> items = page.getContent().stream()
                .map(product -> {
                    ProductVariant variant = cheapestVariants.get(product.getId());
                    return productMapper.toSummary(product, variant,
                            variant == null ? 0 : stockByVariantId.getOrDefault(variant.getId(), 0));
                })
                .toList();

        return PageResponse.<ProductSummaryResponse>builder()
                .pageNo(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalPage(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getById(String productId) {
        Product product = productRepository.findByIdAndDeletedFalseAndIsActiveTrue(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductVariant> productVariants = productVariantRepository
                .findActiveByProductId(productId);
        List<String> variantIds = productVariants.stream().map(ProductVariant::getId).toList();
        Map<String, Integer> stockByVariantId = getStockByVariantId(productVariants);
        Map<String, List<ProductVariantMedia>> mediaByVariant = variantIds.isEmpty()
                ? Map.of()
                : productVariantMediaRepository
                        .findByVariantIds(variantIds)
                        .stream()
                        .collect(Collectors.groupingBy(media -> media.getProductVariant().getId()));
        List<ProductVariantResponse> variants = productVariants.stream()
                .map(variant -> productVariantMapper.toVariantResponse(
                        variant,
                        mediaByVariant.getOrDefault(variant.getId(), List.of()),
                        stockByVariantId.getOrDefault(variant.getId(), 0)))
                .toList();
        return productMapper.toDetail(product, variants);
    }

    private Map<String, Integer> getStockByVariantId(List<ProductVariant> variants) {
        List<String> variantIds = variants.stream().map(ProductVariant::getId).toList();
        if (variantIds.isEmpty()) return Map.of();
        return inventoryRepository.findByProductVariant_IdIn(variantIds).stream()
                .collect(Collectors.toMap(
                        inventory -> inventory.getProductVariant().getId(),
                        inventory -> inventory.getQuantityInStock()));
    }
}
