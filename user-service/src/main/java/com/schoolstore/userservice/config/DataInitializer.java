package com.schoolstore.userservice.config;

import com.schoolstore.userservice.entity.Role;
import com.schoolstore.userservice.entity.User;
import com.schoolstore.userservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// creates the first admin because register only makes customers
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@schoolstore.com")) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail("admin@schoolstore.com");
            admin.setPassword(passwordEncoder.encode("admin12345"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
