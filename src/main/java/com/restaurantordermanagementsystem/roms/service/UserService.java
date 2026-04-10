package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.UserRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.UserResponseDTO;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(UUID id);

    UserResponseDTO updateUser(UUID id, UserRequestDTO request);

    void deleteUser(UUID id);
}