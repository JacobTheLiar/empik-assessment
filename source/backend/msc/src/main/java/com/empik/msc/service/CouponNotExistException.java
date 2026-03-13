package com.empik.msc.service;

public class CouponNotExistException extends RuntimeException {
    public CouponNotExistException(String couponName) {
        super("Coupon with name " + couponName + " does not exist");
    }
}
