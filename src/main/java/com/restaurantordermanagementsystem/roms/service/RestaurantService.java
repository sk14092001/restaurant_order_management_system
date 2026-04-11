package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.RestaurantRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.RestaurantResponseDTO;
import com.restaurantordermanagementsystem.roms.entity.Restaurant;

import java.util.List;
import java.util.UUID;

public interface RestaurantService {
    Restaurant createRestaurant(RestaurantRequestDTO request);
    
    RestaurantResponseDTO addCategoryToRestaurant(UUID restaurantId, UUID categoryId);
    
    List<RestaurantResponseDTO> getAllRestaurants();
    
    List<RestaurantResponseDTO> getRestaurantsPaginated(int pageNo, int pageSize);
}
