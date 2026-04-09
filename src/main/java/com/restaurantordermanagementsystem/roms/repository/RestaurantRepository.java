package com.restaurantordermanagementsystem.roms.repository;

import com.restaurantordermanagementsystem.roms.entity.Restaurant;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    @EntityGraph(attributePaths = {"categories"})
    List<Restaurant> findAll();
}
