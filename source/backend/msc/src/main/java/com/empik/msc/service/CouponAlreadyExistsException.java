package com.empik.msc.service;

public class CouponAlreadyExistsException extends IllegalArgumentException {
    public CouponAlreadyExistsException(String couponName) {
        super("Coupon [%s] already exists".formatted(couponName));
    }
}
