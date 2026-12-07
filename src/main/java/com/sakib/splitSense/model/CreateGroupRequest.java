package com.sakib.splitSense.model;

import jakarta.validation.constraints.NotBlank;

public class CreateGroupRequest {

    @NotBlank(message = "name is required")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}