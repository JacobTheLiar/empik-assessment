package com.empik.msc.repository;

import com.empik.msc.entity.CouponUsage;
import com.empik.msc.entity.CouponUsageId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, CouponUsageId> {

    boolean existsByIdCouponNameAndIdUserId(String couponName, UUID userId);

    int countByIdCouponName(String couponName);

}
