package com.ais.tracker.service;

import com.ais.tracker.entity.User;
import com.ais.tracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;
    private final AuditLogService auditLogService;
    
    public UserService(UserRepository userRepository, 
                      AuthenticationService authenticationService,
                      AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.auditLogService = auditLogService;
    }
    
    /**
     * Create a new user.
     */
    @Transactional
    public User createUser(String username, String email, String password, String role, Long adminUserId) {
        // Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException("Email already exists");
        }
        
        String passwordHash = authenticationService.hashPassword(password);
        
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        
        // Log the action
        if (adminUserId != null) {
            auditLogService.logUserCreation(adminUserId, savedUser.getId(), username);
        }
        
        return savedUser;
    }
    
    /**
     * Update an existing user.
     */
    @Transactional
    public User updateUser(Long userId, String email, String password, String role, Long adminUserId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        StringBuilder changes = new StringBuilder();
        
        if (email != null) {
            // Check if email is already used by another user
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                throw new UserAlreadyExistsException("Email already exists");
            }
            user.setEmail(email);
            changes.append("email, ");
        }
        
        if (password != null) {
            String passwordHash = authenticationService.hashPassword(password);
            user.setPasswordHash(passwordHash);
            changes.append("password, ");
        }
        
        if (role != null) {
            user.setRole(role);
            changes.append("role, ");
        }
        
        User savedUser = userRepository.save(user);
        
        // Log the action
        if (adminUserId != null && changes.length() > 0) {
            String changesStr = changes.substring(0, changes.length() - 2); // Remove trailing ", "
            auditLogService.logUserUpdate(adminUserId, userId, user.getUsername(), changesStr);
        }
        
        return savedUser;
    }
    
    /**
     * Deactivate a user.
     */
    @Transactional
    public void deactivateUser(Long userId, Long adminUserId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        user.setActive(false);
        userRepository.save(user);
        
        // Log the action
        if (adminUserId != null) {
            auditLogService.logUserDeactivation(adminUserId, userId, user.getUsername());
        }
    }
    
    /**
     * Get all users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Get user by ID.
     */
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    /**
     * Get user by username.
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public static class UserAlreadyExistsException extends RuntimeException {
        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }
    
    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
}
