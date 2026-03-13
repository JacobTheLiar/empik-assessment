package com.empik.msc.dto;

import java.util.UUID;

public record RegisterUseResponse(
        String couponName,
        UUID userId
) {
}
