package com.restaurantordermanagementsystem.roms.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RestaurantResponseDTO {

    private UUID id;
    private String name;

    private String location;
    private String coverImage;
    private List<CategoryResponseDTO> categories = new ArrayList<>();

    public RestaurantResponseDTO() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public List<CategoryResponseDTO> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryResponseDTO> categories) {
        this.categories = categories;
    }
}