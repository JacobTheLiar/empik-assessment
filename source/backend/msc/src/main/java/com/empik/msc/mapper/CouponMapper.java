package com.empik.msc.mapper;

import com.empik.msc.dto.CreateCouponRequest;
import com.empik.msc.dto.CreateCouponResponse;
import com.empik.msc.entity.Coupon;
import org.springframework.stereotype.Component;

@Component
public class CouponMapper {

    public Coupon toEntity(CreateCouponRequest request) {
        Coupon coupon = new Coupon();
        coupon.setName(request.name());
        coupon.setMaxUsage(request.maxUsage());
        coupon.setCountryCode(request.countryCode());
        return coupon;
    }

    public CreateCouponResponse toResponse(Coupon coupon) {
        return new CreateCouponResponse(coupon.getName(), coupon.getMaxUsage(), coupon.getCountryCode(), coupon.getCreatedAt());
    }
}
