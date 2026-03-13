package com.empik.msc.controller;

import com.empik.msc.dto.CreateCouponRequest;
import com.empik.msc.dto.CreateCouponResponse;
import com.empik.msc.dto.RegisterUseRequest;
import com.empik.msc.dto.RegisterUseResponse;
import com.empik.msc.service.CouponService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService couponService;


    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCouponResponse createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        return couponService.createCoupon(request);
    }

    @PostMapping("/use")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterUseResponse registerUse(@Valid @RequestBody RegisterUseRequest request, HttpServletRequest httpRequest) {
        return couponService.registerUse(request, httpRequest);
    }
}
