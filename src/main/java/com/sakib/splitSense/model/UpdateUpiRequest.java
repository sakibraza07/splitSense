package com.sakib.splitSense.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateUpiRequest {

    @NotBlank(message = "Enter your UPI ID")
    @Size(max = 100, message = "UPI ID is too long")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+@[a-zA-Z][a-zA-Z0-9]*$",
            message = "UPI ID should look like name@bank")
    private String upiId;

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
}