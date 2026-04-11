package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.DishRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.DishResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DishService {
//    List<DishResponseDTO> createDishes(UUID restaurantId, List<DishRequestDTO> dishRequests);
    
    List<DishResponseDTO> addDishes(UUID restaurantId, List<DishRequestDTO> dishRequests, List<MultipartFile> images);
    
    List<DishResponseDTO> getDishesByRestaurantId(UUID restaurantId);
    
    List<DishResponseDTO> getDishesByRestaurantIdAndCategoryId(UUID restaurantId, UUID categoryId);
}
