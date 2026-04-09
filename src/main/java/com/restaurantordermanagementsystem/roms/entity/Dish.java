package com.restaurantordermanagementsystem.roms.entity;
import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;
@Data
@Entity
public class Dish {

    @Id
    @GeneratedValue
    private UUID id;

    private String name;
    private double price;
    private String description;
    private String image;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    // ✅ IMPORTANT (we added this)
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}