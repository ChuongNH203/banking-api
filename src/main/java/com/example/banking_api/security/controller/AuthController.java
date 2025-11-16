package com.example.banking_api.security.controller;

import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.banking_api.entity.Customer;
import com.example.banking_api.repository.CustomerRepository;
import com.example.banking_api.security.entity.Role;
import com.example.banking_api.security.entity.User;
import com.example.banking_api.security.repository.UserRepository;
import com.example.banking_api.security.service.JwtService;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword())
        );

        String token = jwtService.generateToken(
                request.getUsername(),
                Map.of("role", auth.getAuthorities().iterator().next().getAuthority())
        );

        return Map.of("token", token);
    }

    @PostMapping("/init-admin")
    public Map<String, String> initAdmin() {
        if (userRepository.findByUsername("admin").isPresent()) {
            return Map.of("status", "already-created");
        }

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
        return Map.of("status", "created", "username", "admin", "password", "admin123");
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setCity(request.getCity());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer = customerRepository.save(customer);

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .customer(customer)
                .build();
        userRepository.save(user);

        return Map.of("customerId", customer.getId(), "username", user.getUsername());
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String name;
        private String city;
        private String email;
        private String phone;
    }
}
