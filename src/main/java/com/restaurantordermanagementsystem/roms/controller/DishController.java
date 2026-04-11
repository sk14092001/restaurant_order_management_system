package com.restaurantordermanagementsystem.roms.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurantordermanagementsystem.roms.dto.DishRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.DishResponseDTO;
import com.restaurantordermanagementsystem.roms.service.DishService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/restaurants")
public class DishController {

    private final DishService dishService;

    @Autowired
    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @PostMapping(
            value = "/{id}/dishes",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<DishResponseDTO>> addDishes(
            @PathVariable UUID id,
            @RequestPart(value = "dishes") String dishesJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) throws JsonProcessingException {
        
        ObjectMapper objectMapper = new ObjectMapper();
        // Remove escaped quotes and parse
        String cleanJson = dishesJson.replaceAll("^\"|\"$", "").replace("\\\"", "\"");
        List<DishRequestDTO> dishRequests = objectMapper.readValue(
                cleanJson, 
                new TypeReference<List<DishRequestDTO>>() {}
        );

        return ResponseEntity.ok(
                dishService.addDishes(id, dishRequests, images)
        );
    }

    @GetMapping("/{id}/dishes")
    public ResponseEntity<List<DishResponseDTO>> getDishesByRestaurantId(@PathVariable UUID id) {
        List<DishResponseDTO> dishes = dishService.getDishesByRestaurantId(id);
        return ResponseEntity.ok(dishes);
    }

    @GetMapping("/{id}/category/{categoryId}")
    public ResponseEntity<List<DishResponseDTO>> getDishesByRestaurantIdwithcaraory(@PathVariable UUID id, @PathVariable UUID categoryId) {
        List<DishResponseDTO> dishes = dishService.getDishesByRestaurantIdAndCategoryId(id, categoryId);
        return ResponseEntity.ok(dishes);
    }
}