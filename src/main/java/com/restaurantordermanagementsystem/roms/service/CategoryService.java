package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.CategoryRequestDTO;
import com.restaurantordermanagementsystem.roms.entity.Category;

import java.util.List;

public interface CategoryService {
    Category createCategory(CategoryRequestDTO request);
    List<Category> getAllCategories();
}
