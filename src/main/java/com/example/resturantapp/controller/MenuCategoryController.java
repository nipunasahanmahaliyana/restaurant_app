package com.example.resturantapp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.resturantapp.dto.ApiResponseDTO;
import com.example.resturantapp.models.MenuCategory;
import com.example.resturantapp.service.MenuCategoryService;

import java.util.List;

@RestController
@RequestMapping("/api/menu/categories")
@RequiredArgsConstructor
public class MenuCategoryController {
    private final MenuCategoryService menuCategoryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<MenuCategory>> createCategory(@Valid @RequestBody MenuCategory category) {
        MenuCategory createdCategory = menuCategoryService.createCategory(category);
        return ResponseEntity.ok(ApiResponseDTO.success(createdCategory, "Category created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<MenuCategory>>> getAllCategories() {
        List<MenuCategory> categories = menuCategoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponseDTO.success(categories, "Categories retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<String>> deleteCategory(@PathVariable Long categoryid) {
        menuCategoryService.deleteCategory(categoryid);
        return ResponseEntity.ok(ApiResponseDTO.success(null, "Category deleted successfully"));
    }
}