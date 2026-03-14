package com.empik.msc.service;

import java.util.UUID;

public class CouponAlreadyUsedException extends RuntimeException {
    public CouponAlreadyUsedException(String couponName, UUID userId) {
        super("Coupon with name " + couponName + " is already used by userId " + userId);
    }
}
