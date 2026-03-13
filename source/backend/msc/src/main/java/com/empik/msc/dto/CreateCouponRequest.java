package com.empik.msc.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateCouponRequest(
        @Pattern(regexp = "^[A-Z0-9_-]{1,50}$") String name,
        @NotNull @Min(1) Integer maxUsage,
        @Pattern(regexp = "^[A-Z]{2}$") String countryCode
) {
}
