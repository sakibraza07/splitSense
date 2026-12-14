package com.sakib.splitSense.service;

import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CurrentUser {

    private final UserRepository userRepo;

    public CurrentUser(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User get() {
        // Your JWT stores the user's ID as the subject, so getName() returns e.g. "3"
        Long userId = Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());
        return userRepo.findById(userId)
                .filter(u -> !u.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}