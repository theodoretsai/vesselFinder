package com.ais.tracker.service;

import com.ais.tracker.entity.Session;
import com.ais.tracker.entity.User;
import com.ais.tracker.repository.SessionRepository;
import com.ais.tracker.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

@Service
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final SecretKey jwtKey;
    private final long expirationHours;
    
    public AuthenticationService(
            UserRepository userRepository,
            SessionRepository sessionRepository,
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expiration-hours:24}") long expirationHours) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(12);
        this.jwtKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.expirationHours = expirationHours;
    }
    
    /**
     * Authenticate user and create session token.
     */
    @Transactional
    public String login(String username, String password) {
        Optional<User> userOpt = userRepository.findActiveUserByUsername(username);
        
        if (userOpt.isEmpty()) {
            throw new AuthenticationException("Invalid credentials");
        }
        
        User user = userOpt.get();
        
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials");
        }
        
        // Generate JWT token
        String token = generateToken(user);
        
        // Create session
        LocalDateTime now = LocalDateTime.now();
        Session session = Session.builder()
            .token(token)
            .userId(user.getId())
            .createdAt(now)
            .expiresAt(now.plusHours(expirationHours))
            .build();
        
        sessionRepository.save(session);
        
        // Update last login
        user.setLastLogin(now);
        userRepository.save(user);
        
        return token;
    }
    
    /**
     * Logout user and invalidate token.
     */
    @Transactional
    public void logout(String token) {
        sessionRepository.deleteById(token);
    }
    
    /**
     * Validate token and return user.
     */
    public Optional<User> validateToken(String token) {
        Optional<Session> sessionOpt = sessionRepository.findValidSession(token, LocalDateTime.now());
        
        if (sessionOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Session session = sessionOpt.get();
        return userRepository.findById(session.getUserId());
    }
    
    /**
     * Hash password using bcrypt with cost factor 12.
     */
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }
    
    /**
     * Generate JWT token for user.
     */
    private String generateToken(User user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationHours * 60 * 60 * 1000);
        
        return Jwts.builder()
            .setSubject(user.getUsername())
            .claim("userId", user.getId())
            .claim("role", user.getRole())
            .setIssuedAt(now)
            .setExpiration(expiration)
            .signWith(jwtKey, SignatureAlgorithm.HS256)
            .compact();
    }
    
    /**
     * Register a new user.
     */
    @Transactional
    public User register(String username, String password, String email, String fullName) {
        // Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RegistrationException("Username already exists");
        }
        
        // Create new user with VIEWER role by default
        User user = User.builder()
            .username(username)
            .passwordHash(hashPassword(password))
            .email(email)
            .role("VIEWER")
            .active(true)
            .createdAt(LocalDateTime.now())
            .build();
        
        return userRepository.save(user);
    }
    
    /**
     * Clean up expired sessions.
     */
    @Transactional
    public void cleanupExpiredSessions() {
        sessionRepository.deleteExpiredSessions(LocalDateTime.now());
    }
    
    public static class AuthenticationException extends RuntimeException {
        public AuthenticationException(String message) {
            super(message);
        }
    }
    
    public static class RegistrationException extends RuntimeException {
        public RegistrationException(String message) {
            super(message);
        }
    }
}
