package com.schoolstore.userservice.controller;

import com.schoolstore.userservice.dto.StatusRequest;
import com.schoolstore.userservice.dto.UpdateUserRequest;
import com.schoolstore.userservice.dto.UserResponse;
import com.schoolstore.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get my profile")
    @GetMapping("/me")
    public UserResponse getMe(Authentication auth) {
        return userService.getUser((Long) auth.getPrincipal());
    }

    @Operation(summary = "Update my name and phone")
    @PutMapping("/me")
    public UserResponse updateMe(@Valid @RequestBody UpdateUserRequest request, Authentication auth) {
        return userService.updateUser((Long) auth.getPrincipal(), request);
    }

    @Operation(summary = "Get all users (admin)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @Operation(summary = "Get a user by id (admin)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @Operation(summary = "Activate or deactivate a user (admin)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request, Authentication auth) {
        return userService.changeStatus(id, request.getActive(), (Long) auth.getPrincipal());
    }

    @Operation(summary = "Delete a user (admin)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id, Authentication auth) {
        userService.deleteUser(id, (Long) auth.getPrincipal());
    }
}
