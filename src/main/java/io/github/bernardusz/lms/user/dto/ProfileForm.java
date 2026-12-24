package io.github.bernardusz.lms.user.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfileForm(
    @NotBlank(message = "Full name is required")
    String fullName,

    @NotBlank(message = "NIS/NIP is required")
    String nisNip
) {
}
