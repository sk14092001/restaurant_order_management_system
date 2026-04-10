//package com.restaurantordermanagementsystem.roms.controller;
//
//import com.restaurantordermanagementsystem.roms.dto.UserRequestDTO;
//import com.restaurantordermanagementsystem.roms.dto.UserResponseDTO;
//import com.restaurantordermanagementsystem.roms.service.UserService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/users")
//public class UserController {
//
//    private final UserService userService;
//
//    @Autowired
//    public UserController(UserService userService) {
//        this.userService = userService;
//    }
//
//    @PostMapping
//    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
//        UserResponseDTO createdUser = userService.createUser(request);
//        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
//        List<UserResponseDTO> users = userService.getAllUsers();
//        return ResponseEntity.ok(users);
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable UUID id) {
//        UserResponseDTO user = userService.getUserById(id);
//        return ResponseEntity.ok(user);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable UUID id,
//                                                      @Valid @RequestBody UserRequestDTO request) {
//        UserResponseDTO updatedUser = userService.updateUser(id, request);
//        return ResponseEntity.ok(updatedUser);
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
//        userService.deleteUser(id);
//        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//    }
//}