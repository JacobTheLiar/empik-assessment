package com.empik.msc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class CouponUsageId implements Serializable {
    @Serial
    private static final long serialVersionUID = -5529355573482549223L;

    @Size(max = 50)
    @NotNull
    @Column(name = "coupon_name", nullable = false, length = 50)
    private String couponName;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private UUID userId;
}