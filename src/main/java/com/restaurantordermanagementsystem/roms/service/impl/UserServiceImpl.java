//package com.restaurantordermanagementsystem.roms.service.impl;
//
//import com.restaurantordermanagementsystem.roms.dto.UserRequestDTO;
//import com.restaurantordermanagementsystem.roms.dto.UserResponseDTO;
//import com.restaurantordermanagementsystem.roms.entity.Role;
//import com.restaurantordermanagementsystem.roms.entity.User;
//import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
//import com.restaurantordermanagementsystem.roms.exception.DuplicateResourceException;
//import com.restaurantordermanagementsystem.roms.repository.RoleRepository;
//import com.restaurantordermanagementsystem.roms.repository.UserRepository;
//import com.restaurantordermanagementsystem.roms.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//public class UserServiceImpl implements UserService {
//
//    private final UserRepository userRepository;
//    private final RoleRepository roleRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    private static final String DEFAULT_ROLE = "ROLE_CUSTOMER";
//
//    @Autowired
//    public UserServiceImpl(UserRepository userRepository,
//                           RoleRepository roleRepository,
//                           PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.roleRepository = roleRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Override
//    @Transactional
//    public UserResponseDTO createUser(UserRequestDTO request) {
//        if (userRepository.existsByEmail(request.getEmail())) {
//            throw new DuplicateResourceException("User already exists with email: " + request.getEmail());
//        }
//
//        User user = new User();
//        user.setName(request.getName());
//        user.setEmail(request.getEmail());
//        user.setPassword(passwordEncoder.encode(request.getPassword()));
//        user.setPhone(request.getPhone());
//        user.setAddress(request.getAddress());
//        user.setCreatedAt(LocalDateTime.now());
//
//        Set<Role> roles = resolveRoles(request.getRoles());
//        user.setRoles(roles);
//
//        User savedUser = userRepository.save(user);
//        return mapToResponseDTO(savedUser);
//    }
//
//    @Override
//    public List<UserResponseDTO> getAllUsers() {
//        return userRepository.findAll()
//                .stream()
//                .map(this::mapToResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public UserResponseDTO getUserById(UUID id) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
//        return mapToResponseDTO(user);
//    }
//
//    @Override
//    @Transactional
//    public UserResponseDTO updateUser(UUID id, UserRequestDTO request) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
//
//        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
//            throw new DuplicateResourceException("User already exists with email: " + request.getEmail());
//        }
//
//        user.setName(request.getName());
//        user.setEmail(request.getEmail());
//
//        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
//            user.setPassword(passwordEncoder.encode(request.getPassword()));
//        }
//
//        user.setPhone(request.getPhone());
//        user.setAddress(request.getAddress());
//
//        if (request.getRoles() != null) {
//            Set<Role> roles = resolveRoles(request.getRoles());
//            user.setRoles(roles);
//        }
//
//        User updatedUser = userRepository.save(user);
//        return mapToResponseDTO(updatedUser);
//    }
//
//    @Override
//    @Transactional
//    public void deleteUser(UUID id) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
//        userRepository.delete(user);
//    }
//
//    private Set<Role> resolveRoles(List<String> roleNames) {
//        Set<Role> roles = new HashSet<>();
//
//        if (roleNames == null || roleNames.isEmpty()) {
//            Role defaultRole = roleRepository.findByName(DEFAULT_ROLE)
//                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", DEFAULT_ROLE));
//            roles.add(defaultRole);
//        } else {
//            for (String roleName : roleNames) {
//                Role role = roleRepository.findByName(roleName)
//                        .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
//                roles.add(role);
//            }
//        }
//
//        return roles;
//    }
//
//    private UserResponseDTO mapToResponseDTO(User user) {
//        UserResponseDTO dto = new UserResponseDTO();
//        dto.setId(user.getId());
//        dto.setName(user.getName());
//        dto.setEmail(user.getEmail());
//        dto.setPhone(user.getPhone());
//        dto.setAddress(user.getAddress());
//        dto.setCreatedAt(user.getCreatedAt());
//
//        if (user.getRoles() != null) {
//            dto.setRoles(
//                    user.getRoles()
//                            .stream()
//                            .map(Role::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        return dto;
//    }
//}