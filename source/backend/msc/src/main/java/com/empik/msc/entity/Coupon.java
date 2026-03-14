package com.empik.msc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "coupons")
public class Coupon {
    @Id
    @Size(max = 50)
    @Column(name = "name", nullable = false, length = 50, updatable = false)
    private String name;


    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private Instant createdAt;

    @NotNull
    @Column(name = "max_usage", nullable = false)
    private Integer maxUsage;

    @Size(max = 2)
    @NotNull
    @Column(name = "country_code", nullable = false, length = 2, updatable = false)
    private String countryCode;


}