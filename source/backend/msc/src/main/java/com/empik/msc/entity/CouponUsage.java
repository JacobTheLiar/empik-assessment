package com.empik.msc.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "coupon_usages")
public class CouponUsage {
    @EmbeddedId
    private CouponUsageId id;
}