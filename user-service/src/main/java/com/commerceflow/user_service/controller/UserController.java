package com.commerceflow.user_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.commerceflow.user_service.dto.AuthResponse;
import com.commerceflow.user_service.dto.LoginRequest;
import com.commerceflow.user_service.dto.RegisterRequest;
import com.commerceflow.user_service.model.User;
import com.commerceflow.user_service.service.UserService;

import lombok.RequiredArgsConstructor;

   @RestController
	@RequestMapping("/api/users")
	@RequiredArgsConstructor
	public class UserController {

	    private final UserService userService;

	    @PostMapping("/register")
	    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
	        userService.register(request);
	        return new ResponseEntity<>("User registered successfully", HttpStatus.CREATED);
	    }

	    @PostMapping("/login")
	    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
	        AuthResponse response = userService.login(request);
	        return ResponseEntity.ok(response);
	    }
	    
	   

	    @GetMapping
	    public ResponseEntity<List<User>> getAllUsers() {
	        return ResponseEntity.ok(userService.getAllUsers());
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<User> getUserById(@PathVariable Long id) {
	        return userService.getUserById(id)
	                .map(ResponseEntity::ok)
	                .orElse(ResponseEntity.notFound().build());
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
	        userService.deleteUser(id);
	        return ResponseEntity.noContent().build();
	    }
	}

