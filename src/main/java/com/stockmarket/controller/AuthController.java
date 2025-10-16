package com.stockmarket.controller;

import com.stockmarket.dto.*;
import com.stockmarket.model.User;
import com.stockmarket.dto.RegisterRequest;
import com.stockmarket.security.JwtUtil;
import com.stockmarket.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userService.findByUsername(request.getUsername())
                .orElse(null);
            
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("User not found. Please register."));
            }
            // Validate password
            if (!userService.validatePassword(request.getPassword(), user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid credentials"));
            }
            
            String token = jwtUtil.generateToken(user.getUsername());
            
            LoginResponse response = new LoginResponse(
                token,
                user.getUsername(),
                user.getBalance(),
                user.getPortfolio()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/guest")
    public ResponseEntity<?> guestLogin() {
        try {
            String guestUsername = "Guest_" + System.currentTimeMillis();
            User user = userService.registerUser(guestUsername, "guest", true);
            
            String token = jwtUtil.generateToken(user.getUsername());
            
            LoginResponse response = new LoginResponse(
                token,
                user.getUsername(),
                user.getBalance(),
                user.getPortfolio()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Guest login successful", response));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            if (userService.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("Username already exists"));
            }

            User user = userService.registerUser(request.getUsername(), request.getPassword(), false);

            // Do not auto-login; just confirm creation
            UserDataResponse response = new UserDataResponse(
                user.getUsername(),
                user.getBalance(),
                user.getPortfolio()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid token"));
            }
            
            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);
            
            if (jwtUtil.validateToken(token, username)) {
                User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
                
                UserDataResponse response = new UserDataResponse(
                    user.getUsername(),
                    user.getBalance(),
                    user.getPortfolio()
                );
                
                return ResponseEntity.ok(ApiResponse.success("Token valid", response));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid token"));
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}