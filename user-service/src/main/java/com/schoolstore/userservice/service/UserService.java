package com.schoolstore.userservice.service;

import com.schoolstore.userservice.dto.*;
import com.schoolstore.userservice.entity.Role;
import com.schoolstore.userservice.entity.User;
import com.schoolstore.userservice.exception.ConflictException;
import com.schoolstore.userservice.exception.NotFoundException;
import com.schoolstore.userservice.exception.UnauthorizedException;
import com.schoolstore.userservice.repository.UserRepository;
import com.schoolstore.userservice.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(Role.CUSTOMER);
        return UserResponse.fromUser(userRepository.save(user));
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Wrong email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Wrong email or password");
        }
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, user.getId(), user.getRole());
    }

    public UserResponse getUser(Long id) {
        return UserResponse.fromUser(findUser(id));
    }

    public List<UserResponse> getAllUsers() {
        List<UserResponse> list = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            list.add(UserResponse.fromUser(user));
        }
        return list;
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUser(id);
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        return UserResponse.fromUser(userRepository.save(user));
    }

    public UserResponse changeStatus(Long id, boolean active, Long adminId) {
        if (id.equals(adminId) && !active) {
            throw new ConflictException("You cannot deactivate your own account");
        }
        User user = findUser(id);
        user.setActive(active);
        return UserResponse.fromUser(userRepository.save(user));
    }

    public void deleteUser(Long id, Long adminId) {
        if (id.equals(adminId)) {
            throw new ConflictException("You cannot delete your own account");
        }
        userRepository.delete(findUser(id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
