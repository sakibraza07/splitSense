package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.DeleteAccountRequest;
import com.sakib.splitSense.model.UpdateUpiRequest;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.UserRepository;
import com.sakib.splitSense.service.AccountService;
import com.sakib.splitSense.service.CurrentUser;
import com.sakib.splitSense.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.sakib.splitSense.model.ChangePasswordRequest;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CurrentUser currentUser;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountService accountService;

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

    @PostMapping("/me/delete")
    public ResponseEntity<Void> deleteMyAccount(@Valid @RequestBody DeleteAccountRequest request) {
        accountService.deleteMyAccount(request.password());
        return ResponseEntity.noContent().build();

    }

    @PostMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request) {
        accountService.changeMyPassword(request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
    @PutMapping(value = "/me/avatar", consumes = "image/jpeg")
    public ResponseEntity<Void> uploadMyAvatar(@RequestBody byte[] image) {
        if (image.length == 0 || image.length > 200_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo is too large");
        }
        User user = currentUser.get();
        user.setAvatar(image);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/avatar")
    public ResponseEntity<byte[]> getMyAvatar() {
        byte[] avatar = currentUser.get().getAvatar();
        if (avatar == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(avatar);
    }

    @DeleteMapping("/me/avatar")
    public ResponseEntity<Void> deleteMyAvatar() {
        User user = currentUser.get();
        user.setAvatar(null);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getUserAvatar(@PathVariable Long id) {
        byte[] avatar = accountService.getVisibleAvatar(id);
        if (avatar == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(avatar);
    }

    private boolean isSelf(Long id, Authentication authentication) {
        return String.valueOf(id).equals(authentication.getName());
    }
}
