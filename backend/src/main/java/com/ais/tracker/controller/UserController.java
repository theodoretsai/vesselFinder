package com.ais.tracker.controller;

import com.ais.tracker.dto.CreateUserRequest;
import com.ais.tracker.dto.UpdateUserRequest;
import com.ais.tracker.dto.UserResponse;
import com.ais.tracker.entity.User;
import com.ais.tracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication) {
        try {
            Long adminUserId = getAuthenticatedUserId(authentication);
            
            User user = userService.createUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getRole(),
                adminUserId
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserResponse.fromEntity(user));
        } catch (UserService.UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserResponse> response = users.stream()
            .map(UserResponse::fromEntity)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(user -> ResponseEntity.ok(UserResponse.fromEntity(user)))
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(null));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {
        try {
            Long adminUserId = getAuthenticatedUserId(authentication);
            
            User user = userService.updateUser(
                id,
                request.getEmail(),
                request.getPassword(),
                request.getRole(),
                adminUserId
            );
            
            return ResponseEntity.ok(UserResponse.fromEntity(user));
        } catch (UserService.UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (UserService.UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deactivateUser(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long adminUserId = getAuthenticatedUserId(authentication);
            userService.deactivateUser(id, adminUserId);
            return ResponseEntity.ok(Map.of("message", "User deactivated successfully"));
        } catch (UserService.UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    private Long getAuthenticatedUserId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        
        String username = authentication.getName();
        return userService.getUserByUsername(username)
            .map(User::getId)
            .orElse(null);
    }
}
