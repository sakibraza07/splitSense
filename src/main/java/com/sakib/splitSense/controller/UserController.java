package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.UpdateUpiRequest;
import com.sakib.splitSense.model.UpdateUserRequest;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.UserRepository;
import com.sakib.splitSense.service.CurrentUser;
import com.sakib.splitSense.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CurrentUser currentUser;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/me")
    public User getCurrentUser(Authentication authentication) {
        return userService.getUserById(Long.valueOf(authentication.getName()));
    }

    // saves the UPI ID of whoever is logged in, so nobody can change someone else's
    @PutMapping("/me/upi")
    public User updateMyUpiId(@Valid @RequestBody UpdateUpiRequest request) {
        User user = currentUser.get();
        user.setUpiId(request.getUpiId());
        return userRepository.save(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id, Authentication authentication) {
        if (!isSelf(id, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "You can only view your own account"));
        }
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @Valid @RequestBody UpdateUserRequest request,
                                        Authentication authentication) {
        if (!isSelf(id, authentication)) {
            return forbidden();
        }
        return ResponseEntity.ok(userService.updateUser(id, request.name(), request.email()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, Authentication authentication) {
        if (!isSelf(id, authentication)) {
            return forbidden();
        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isSelf(Long id, Authentication authentication) {
        return String.valueOf(id).equals(authentication.getName());
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "You can only change your own account"));
    }
}