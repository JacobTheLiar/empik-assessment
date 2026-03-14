package com.empik.msc.service;

public class CouponNotAvailableInCountryException extends RuntimeException {
    public CouponNotAvailableInCountryException(String couponName, String countryCode) {
        super("Coupon with name " + couponName + " is not available in your country " + countryCode);
    }
}
