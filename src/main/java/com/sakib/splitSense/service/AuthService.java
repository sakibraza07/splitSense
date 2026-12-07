package com.sakib.splitSense.service;

import com.sakib.splitSense.model.AuthResponse;
import com.sakib.splitSense.model.CreateUserRequest;
import com.sakib.splitSense.model.LoginRequest;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Transactional
    public AuthResponse register(CreateUserRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user = userRepository.save(user);

        return toResponse(user);
    }

    public Optional<AuthResponse> login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        return userRepository.findByEmail(email)
                .filter(u -> u.getPasswordHash() != null
                        && passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .map(this::toResponse);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.createToken(user), user.getId(), user.getName(), user.getEmail());
    }
}