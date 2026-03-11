package com.empik.msc.repository;

import com.empik.msc.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, String> {

    boolean existsByNameAndCountryCode(String name, String countryCode);

}
