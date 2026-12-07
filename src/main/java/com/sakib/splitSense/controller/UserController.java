package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.UpdateUserRequest;
import com.sakib.splitSense.model.User;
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

    @GetMapping("/me")
    public User getCurrentUser(Authentication authentication) {
        return userService.getUserById(Long.valueOf(authentication.getName()));
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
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