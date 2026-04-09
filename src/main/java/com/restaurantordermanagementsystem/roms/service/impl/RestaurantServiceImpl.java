package com.restaurantordermanagementsystem.roms.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurantordermanagementsystem.roms.dto.CategoryResponseDTO;
import com.restaurantordermanagementsystem.roms.dto.RestaurantRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.RestaurantResponseDTO;
import com.restaurantordermanagementsystem.roms.entity.Category;
import com.restaurantordermanagementsystem.roms.entity.Restaurant;
import com.restaurantordermanagementsystem.roms.exception.DuplicateResourceException;
import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
import com.restaurantordermanagementsystem.roms.repository.CategoryRepository;
import com.restaurantordermanagementsystem.roms.repository.RestaurantRepository;
import com.restaurantordermanagementsystem.roms.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final Cloudinary cloudinary;

    @Autowired
    public RestaurantServiceImpl(RestaurantRepository restaurantRepository, 
                                 CategoryRepository categoryRepository, 
                                 Cloudinary cloudinary) {
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
        this.cloudinary = cloudinary;
    }

    @Override
    public Restaurant createRestaurant(RestaurantRequestDTO request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setLocation(request.getLocation());

        // Upload cover image to Cloudinary if provided
        if (request.getCoverImage() != null && !request.getCoverImage().isEmpty()) {
            String imageUrl = uploadImageToCloudinary(request.getCoverImage());
            restaurant.setCoverImage(imageUrl);
        }

        return restaurantRepository.save(restaurant);
    }

    private String uploadImageToCloudinary(MultipartFile file) {
        try {
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "restaurants",
                            "resource_type", "auto"
                    )
            );
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image to Cloudinary: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Restaurant addCategoryToRestaurant(UUID restaurantId, UUID categoryId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        if (restaurant.getCategories().contains(category)) {
            throw new DuplicateResourceException(
                String.format("Category with id '%s' is already linked to restaurant with id '%s'", 
                              categoryId, restaurantId)
            );
        }

        restaurant.getCategories().add(category);
        return restaurantRepository.save(restaurant);
    }

    @Override
    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToRestaurantResponseDTO)
                .toList();
    }

    private RestaurantResponseDTO mapToRestaurantResponseDTO(Restaurant restaurant) {
        RestaurantResponseDTO dto = new RestaurantResponseDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setLocation(restaurant.getLocation());
        dto.setCoverImage(restaurant.getCoverImage());
        
        if (restaurant.getCategories() != null) {
            dto.setCategories(
                restaurant.getCategories()
                    .stream()
                    .map(category -> new CategoryResponseDTO(category.getId(), category.getName()))
                    .toList()
            );
        }
        
        return dto;
    }
}
