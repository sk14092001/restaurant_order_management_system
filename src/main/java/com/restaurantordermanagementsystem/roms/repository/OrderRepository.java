package com.restaurantordermanagementsystem.roms.repository;

import com.restaurantordermanagementsystem.roms.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    @EntityGraph(attributePaths = {"user", "restaurant", "dishes"})
    Optional<Order> findWithDetailsById(UUID id);
}