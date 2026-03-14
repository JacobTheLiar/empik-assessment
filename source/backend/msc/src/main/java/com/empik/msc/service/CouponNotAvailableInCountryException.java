package com.empik.msc.service;

public class CouponNotAvailableInCountryException extends RuntimeException {
    public CouponNotAvailableInCountryException(String couponName) {
        super("Coupon with name " + couponName + " is not available in your country");
    }
}
