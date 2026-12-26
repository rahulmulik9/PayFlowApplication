package com.rahul.payflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BeneficiaryRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(max = 50) String nickname
) {
}