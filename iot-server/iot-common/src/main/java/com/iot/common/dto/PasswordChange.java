package com.iot.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordChange {
    @NotBlank
    private String oldPassword;
    @NotBlank
    private String newPassword;
}
