package com.empik.msc.dto;


import java.time.Instant;

public record CreateCouponResponse(
        String name,
        Integer maxUsage,
        String countryCode,
        Instant createdAt
) {
}
