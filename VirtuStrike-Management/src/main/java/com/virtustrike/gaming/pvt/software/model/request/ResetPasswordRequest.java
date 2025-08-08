package com.virtustrike.gaming.pvt.software.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;
    private String newPassword;
}