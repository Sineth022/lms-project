package com.lms.manegment.system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeEmailRequest {
    @Email @NotBlank
    private String newEmail;

    @NotBlank
    private String currentPassword;
}
