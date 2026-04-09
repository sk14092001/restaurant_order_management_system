package com.restaurantordermanagementsystem.roms.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    private String name;
    private String email;
    private String password;
    private String phone;
    private String address;
    private String role;;
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user")
    private List<Order> orders;
}
