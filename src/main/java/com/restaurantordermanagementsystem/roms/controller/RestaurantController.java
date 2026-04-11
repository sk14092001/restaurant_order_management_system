package com.restaurantordermanagementsystem.roms.controller;

import com.restaurantordermanagementsystem.roms.dto.RestaurantRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.RestaurantResponseDTO;
import com.restaurantordermanagementsystem.roms.entity.Restaurant;
import com.restaurantordermanagementsystem.roms.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @ModelAttribute RestaurantRequestDTO request) {
        Restaurant createdRestaurant = restaurantService.createRestaurant(request);
        return new ResponseEntity<>(createdRestaurant, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/categories/{categoryId}")
    public ResponseEntity<RestaurantResponseDTO> addCategoryToRestaurant(@PathVariable UUID id, @PathVariable UUID categoryId) {
        RestaurantResponseDTO updatedRestaurant = restaurantService.addCategoryToRestaurant(id, categoryId);
        return new ResponseEntity<>(updatedRestaurant, HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<RestaurantResponseDTO>> getAllRestaurants() {
        List<RestaurantResponseDTO> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("pagination")
    public ResponseEntity<List<RestaurantResponseDTO>> getPageRestaurants(
            @RequestParam(required = false,defaultValue = "1") int pageNo,
            @RequestParam(required = false,defaultValue = "5") int pageSize) {

        List<RestaurantResponseDTO> restaurants = restaurantService.getRestaurantsPaginated(pageNo, pageSize);
        return ResponseEntity.ok(restaurants);
    }
}
