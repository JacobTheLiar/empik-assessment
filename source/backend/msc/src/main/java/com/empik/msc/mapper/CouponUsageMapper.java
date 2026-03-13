package com.empik.msc.mapper;

import com.empik.msc.dto.RegisterUseRequest;
import com.empik.msc.dto.RegisterUseResponse;
import com.empik.msc.entity.CouponUsage;
import com.empik.msc.entity.CouponUsageId;
import org.springframework.stereotype.Component;

@Component
public class CouponUsageMapper {

    public  CouponUsage toEntity(RegisterUseRequest request) {
        CouponUsageId coupon = new CouponUsageId();
        coupon.setCouponName(request.couponName());
        coupon.setUserId(request.userId());

        CouponUsage couponUsage = new CouponUsage();
        couponUsage.setId(coupon);
        return couponUsage;
    }

    public RegisterUseResponse toResponse(CouponUsage coupon) {
        return new RegisterUseResponse(coupon.getId().getCouponName(), coupon.getId().getUserId());
    }
}
