package com.empik.msc.service;

public class CouponNotAvailableException extends RuntimeException {
    public CouponNotAvailableException(String couponName) {
        super("Coupon with name " + couponName + " is no longer available");
    }
}
