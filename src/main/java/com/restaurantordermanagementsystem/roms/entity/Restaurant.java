package com.restaurantordermanagementsystem.roms.entity;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
public class Restaurant {

    @Id
    @GeneratedValue
    private UUID id;

    private String name;
    private String location;
    private String coverImage;

    @ManyToMany
    @JoinTable(
            name = "restaurant_category",
            joinColumns = @JoinColumn(name = "restaurant_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories;
}