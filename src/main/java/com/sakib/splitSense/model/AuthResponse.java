package com.sakib.splitSense.model;

public record AuthResponse(String token, Long userId, String name, String email) {
}