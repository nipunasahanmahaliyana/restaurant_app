package com.example.resturantapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.resturantapp.models.MenuCategory;
import com.example.resturantapp.repository.MenuCategoryRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuCategoryService {
    private final MenuCategoryRepo menucategoryRepository;

    public MenuCategory createCategory(MenuCategory category) {
        return menucategoryRepository.save(category);
    }

    public List<MenuCategory> getAllCategories() {
        return menucategoryRepository.findAll();
    }

    public void deleteCategory(Long catogoryid) {
        MenuCategory category = menucategoryRepository.findById(catogoryid)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        menucategoryRepository.delete(category);
    }
}
