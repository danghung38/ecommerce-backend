package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.ProductRequest;
import com.danghung.ecommerce.dto.request.ProductFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.entity.*;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductMapper;
import com.danghung.ecommerce.repository.*;
import com.danghung.ecommerce.service.itf.ProductService;
import com.danghung.ecommerce.service.itf.ProductVariantService;
import com.danghung.ecommerce.utils.PageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductServiceImpl implements ProductService {
    CategoryRepository categoryRepository;
    ProductRepository productRepository;
    ProductVariantRepository productVariantRepository;
    ProductMapper productMapper;
    ProductVariantService productVariantService;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(ProductRequest request) {
        Product product = productMapper.toEntity(request);
        product.setCategory(getActiveCategory(request.categoryId()));
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getAll(ProductFilterRequest request) {
        return getProducts(request, true);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<ProductSummaryResponse> getAllForAdmin(ProductFilterRequest request) {
        return getProducts(request, false);
    }

    private PageResponse<ProductSummaryResponse> getProducts(ProductFilterRequest request, boolean activeOnly) {
        if (request.minPrice() != null
                && request.maxPrice() != null
                && request.minPrice().compareTo(request.maxPrice()) > 0) {
            throw new AppException(ErrorCode.INVALID_PRICE_RANGE);
        }

        Pageable pageable = PageUtil.createPageable(request.pageNo(), request.pageSize(), request.sortBy(),
                "id", "name", "createdAt", "updatedAt");
        Page<ProductSummaryResponse> page = productRepository.findCatalog(request.categoryId(), request.keyword(),
                request.minPrice(), request.maxPrice(), activeOnly, pageable).map(productMapper::toSummary);

        return PageResponse.<ProductSummaryResponse>builder()
                           .pageNo(page.getNumber() + 1)
                           .pageSize(page.getSize())
                           .totalPage(page.getTotalPages())
                           .totalElements(page.getTotalElements())
                           .items(page.getContent())
                           .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getById(String productId) {
        Product product = productRepository.findByIdAndDeletedFalseAndIsActiveTrue(productId)
                                           .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductVariantResponse> variants = productVariantService.getResponses(
                productVariantRepository.findByProductId(productId, true));
        return productMapper.toDetail(product, variants);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse update(String productId, ProductRequest request) {
        Product product = getProductForUpdate(productId);
        if (!product.getCategory().getId().equals(request.categoryId())) {
            product.setCategory(getActiveCategory(request.categoryId()));
        }
        productMapper.update(request, product);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse updateStatus(String productId, UpdateStatusRequest request) {
        Product product = getProductForUpdate(productId);
        product.setIsActive(request.isActive());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String productId) {
        Product product = getProductForUpdate(productId);
        product.setDeleted(true);
        product.setIsActive(false);

        productVariantRepository.findByProductId(productId, false).forEach(ProductVariant::softDelete);
    }

    private Product getProductForUpdate(String productId) {
        return productRepository.findByIdForUpdate(productId)
                                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private Category getActiveCategory(String categoryId) {
        return categoryRepository.findByIdForUpdate(categoryId)
                                 .filter(Category::getIsActive)
                                 .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}
