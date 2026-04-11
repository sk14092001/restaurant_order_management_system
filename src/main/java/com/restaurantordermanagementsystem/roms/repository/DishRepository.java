package com.restaurantordermanagementsystem.roms.repository;

import com.restaurantordermanagementsystem.roms.entity.Dish;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DishRepository extends JpaRepository<Dish, UUID> {

    @EntityGraph(attributePaths = {"category"})
    List<Dish> findByRestaurantId(UUID restaurantId);
    
    @EntityGraph(attributePaths = {"category"})
    List<Dish> findByRestaurantIdAndCategoryId(UUID restaurantId, UUID categoryId);
    
    List<Dish> findAllByIdIn(List<UUID> ids);
}
