package com.empik.msc.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record RegisterUseRequest(
        @Pattern(regexp = "^[A-Z0-9_-]{1,50}$") String couponName,
        @NotNull UUID userId
) {
}
