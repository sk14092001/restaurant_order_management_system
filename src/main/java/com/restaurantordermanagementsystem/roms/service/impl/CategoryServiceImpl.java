package com.restaurantordermanagementsystem.roms.service.impl;

import com.restaurantordermanagementsystem.roms.dto.CategoryRequestDTO;
import com.restaurantordermanagementsystem.roms.entity.Category;
import com.restaurantordermanagementsystem.roms.repository.CategoryRepository;
import com.restaurantordermanagementsystem.roms.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        
        // Clear restaurants collection to prevent infinite recursion
        categories.forEach(category -> category.setRestaurants(List.of()));
        
        return categories;
    }

    @Override
    public Category createCategory(CategoryRequestDTO request) {
        Category category = new Category();
        category.setName(request.getName());
        return categoryRepository.save(category);
    }
}