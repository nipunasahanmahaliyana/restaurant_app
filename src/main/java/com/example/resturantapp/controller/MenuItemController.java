package com.example.resturantapp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.resturantapp.dto.ApiResponseDTO;
import com.example.resturantapp.dto.MenuItemDTO;
import com.example.resturantapp.models.MenuItem;
import com.example.resturantapp.service.MenuItemService;

import java.util.List;

@RestController
@RequestMapping("/api/menu/items")
@RequiredArgsConstructor
public class MenuItemController {
    private final MenuItemService menuitemService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<MenuItem>> createMenuItem(@Valid @RequestBody MenuItemDTO menuitemDTO) {
        MenuItem menuitem = menuitemService.createMenuItem(menuitemDTO);
        return ResponseEntity.ok(ApiResponseDTO.success(menuitem, "Menu item created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<MenuItem>>> getMenuItems(
            @RequestParam(required = false) Long categoryid) {
        List<MenuItem> items;
        if (categoryid != null) {
            items = menuitemService.getMenuItemsByCategory(categoryid);
        } else {
            items = menuitemService.getAllMenuItems();
        }
        return ResponseEntity.ok(ApiResponseDTO
                .success(items, "Menu items retrieved successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<MenuItem>> updateMenuItem(@PathVariable Long menuitemid,
            @Valid @RequestBody MenuItemDTO menuItemDTO) {
        MenuItem menuItem = menuitemService.updateMenuItem(menuitemid, menuItemDTO);
        return ResponseEntity.ok(ApiResponseDTO.success(menuItem, "Menu item updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<String>> deleteMenuItem(@PathVariable Long menuitemid) {
        menuitemService.deleteMenuItem(menuitemid);
        return ResponseEntity.ok(ApiResponseDTO.success(null, "Menu item deleted successfully"));
    }

    @PostMapping("/{id}/image")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponseDTO<MenuItem>> uploadImage(@PathVariable Long menuitemid,
            @RequestParam("file") MultipartFile file) {
        MenuItem menuItem = menuitemService.uploadImage(menuitemid, file);
        return ResponseEntity.ok(ApiResponseDTO.success(menuItem, "Image uploaded successfully"));
    }
}