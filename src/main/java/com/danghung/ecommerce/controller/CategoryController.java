package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CategoryRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import com.danghung.ecommerce.service.itf.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Categories", description = "Product category management")
public class CategoryController {
    CategoryService categoryService;

    @Operation(summary = "Get active categories for product management")
    @GetMapping
    public ApiResponse<List<CategoryResponse>> getAllActive() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .message("Categories retrieved successfully")
                .result(categoryService.getAllActive())
                .build();
    }

    @Operation(summary = "Create a category", description = "Restores a soft-deleted category with the same name and enables it. Admin only.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryResponse> create(@RequestBody @Valid CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Category created successfully")
                .result(categoryService.create(request))
                .build();
    }

    @Operation(summary = "Get all categories", description = "Includes active and inactive categories, excluding soft-deleted categories. Admin only.")
    @GetMapping("/all")
    public ApiResponse<List<CategoryResponse>> getAll() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .message("Categories retrieved successfully")
                .result(categoryService.getAll())
                .build();
    }

    @Operation(summary = "Update a category",
            description = "Updates name, description and parentId. A null parentId makes this a root category; self-parenting and cycles are rejected. Admin only.")
    @PutMapping("/{categoryId}")
    public ApiResponse<CategoryResponse> update(@PathVariable String categoryId,
                                               @RequestBody @Valid CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .message("Category updated successfully")
                .result(categoryService.update(categoryId, request))
                .build();
    }

    @Operation(summary = "Enable or disable a category", description = "Sets isActive without changing its products. Admin only.")
    @PatchMapping("/{categoryId}/status")
    public ApiResponse<CategoryResponse> updateStatus(@PathVariable String categoryId,
                                                     @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .message("Category status updated successfully")
                .result(categoryService.updateStatus(categoryId, request))
                .build();
    }

    @Operation(summary = "Soft delete a category", description = "Only allows deletion when no non-deleted products or child categories remain. Admin only.")
    @DeleteMapping("/{categoryId}")
    public ApiResponse<Void> delete(@PathVariable String categoryId) {
        categoryService.delete(categoryId);
        return ApiResponse.<Void>builder()
                .message("Category deleted successfully")
                .build();
    }
}
