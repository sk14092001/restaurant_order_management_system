package com.restaurantordermanagementsystem.roms.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurantordermanagementsystem.roms.dto.DishRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.DishResponseDTO;
import com.restaurantordermanagementsystem.roms.entity.Category;
import com.restaurantordermanagementsystem.roms.entity.Dish;
import com.restaurantordermanagementsystem.roms.entity.Restaurant;
import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
import com.restaurantordermanagementsystem.roms.repository.CategoryRepository;
import com.restaurantordermanagementsystem.roms.repository.DishRepository;
import com.restaurantordermanagementsystem.roms.repository.RestaurantRepository;
import com.restaurantordermanagementsystem.roms.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl implements DishService {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final Cloudinary cloudinary;

    @Autowired
    public DishServiceImpl(DishRepository dishRepository,
                           RestaurantRepository restaurantRepository,
                           CategoryRepository categoryRepository,
                           Cloudinary cloudinary) {
        this.dishRepository = dishRepository;
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
        this.cloudinary = cloudinary;
    }

//    @Override
//    @Transactional
//    public List<DishResponseDTO> createDishes(UUID restaurantId, List<DishRequestDTO> dishRequests) {
//        Restaurant restaurant = restaurantRepository.findById(restaurantId)
//                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));
//
//        List<Dish> dishesToCreate = new ArrayList<>();
//
//        for (DishRequestDTO request : dishRequests) {
//            Category category = categoryRepository.findById(request.getCategoryId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
//
//            Dish dish = new Dish();
//            dish.setName(request.getName());
//            dish.setPrice(request.getPrice());
//            dish.setDescription(request.getDescription());
//            dish.setRestaurant(restaurant);
//            dish.setCategory(category);
//
//            if (request.getImage() != null && !request.getImage().isEmpty()) {
//                String imageUrl = uploadImageToCloudinary(request.getImage());
//                dish.setImage(imageUrl);
//            }
//
//            dishesToCreate.add(dish);
//        }
//
//        List<Dish> savedDishes = dishRepository.saveAll(dishesToCreate);
//
//        return savedDishes.stream()
//                .map(this::mapToResponseDTO)
//                .collect(Collectors.toList());
//    }

    private String uploadImageToCloudinary(MultipartFile file) {
        try {
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "dishes",
                            "resource_type", "auto"
                    )
            );
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload dish image: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DishResponseDTO> getDishesByRestaurantId(UUID restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        return dishRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    public List<DishResponseDTO> getDishesByRestaurantIdAndCategoryId(UUID restaurantId, UUID categoryId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));
        
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        return dishRepository.findByRestaurantIdAndCategoryId(restaurantId, categoryId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public List<DishResponseDTO> addDishes(UUID restaurantId, List<DishRequestDTO> dishRequests, List<MultipartFile> images) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        if (dishRequests.size() != images.size()) {
            throw new IllegalArgumentException("Number of dishes and images must match");
        }

        List<Dish> dishesToCreate = new ArrayList<>();

        for (int i = 0; i < dishRequests.size(); i++) {
            DishRequestDTO request = dishRequests.get(i);
            MultipartFile imageFile = images.get(i);

            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

            Dish dish = new Dish();
            dish.setName(request.getName());
            dish.setPrice(request.getPrice());
            dish.setDescription(request.getDescription());
            dish.setRestaurant(restaurant);
            dish.setCategory(category);

            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = uploadImageToCloudinary(imageFile);
                dish.setImage(imageUrl);
            }

            dishesToCreate.add(dish);
        }

        List<Dish> savedDishes = dishRepository.saveAll(dishesToCreate);

        return savedDishes.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private DishResponseDTO mapToResponseDTO(Dish dish) {
        DishResponseDTO dto = new DishResponseDTO();
        dto.setId(dish.getId());
        dto.setName(dish.getName());
        dto.setPrice(dish.getPrice());
        dto.setDescription(dish.getDescription());
        dto.setImageUrl(dish.getImage());
        
        if (dish.getCategory() != null) {
            dto.setCategoryId(dish.getCategory().getId());
            dto.setCategoryName(dish.getCategory().getName());
        }
        
        return dto;
    }
}
