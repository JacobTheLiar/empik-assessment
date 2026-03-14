package com.empik.msc.service;

import com.empik.msc.common.CountryCodeService;
import com.empik.msc.dto.CreateCouponRequest;
import com.empik.msc.dto.CreateCouponResponse;
import com.empik.msc.dto.RegisterUseRequest;
import com.empik.msc.dto.RegisterUseResponse;
import com.empik.msc.entity.Coupon;
import com.empik.msc.mapper.CouponMapper;
import com.empik.msc.mapper.CouponUsageMapper;
import com.empik.msc.repository.CouponRepository;
import com.empik.msc.repository.CouponUsageRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponMapper couponMapper;
    private final CouponUsageMapper couponUsageMapper;
    private final CountryCodeService countryCodeService;

    @Transactional
    public CreateCouponResponse createCoupon(CreateCouponRequest request) {
        String couponName = request.name().toUpperCase();
        log.info("Registering coupon with name {}}",  couponName);

        return Optional.of(request)
                .filter(_ -> !couponRepository.existsByName(couponName))
                .map(couponMapper::toEntity)
                .map(couponRepository::save)
                .map(couponMapper::toResponse)
                .orElseThrow(() -> new CouponAlreadyExistsException(couponName));
    }

    @Transactional()
    public RegisterUseResponse registerUse(RegisterUseRequest request, HttpServletRequest httpRequest) {
        String couponName = request.couponName().toUpperCase();
        log.info("Registering usage coupon with name {} by userId {}",  couponName, request.userId());
        Coupon coupon = couponRepository
                .findByName(couponName)
                .orElseThrow(() -> {
                    log.warn("Coupon {} not found", couponName);
                    return new CouponNotExistException(couponName);
                });

        if (!isCouponAvailableInCountry(coupon, httpRequest)){
            log.warn("Coupon {} is not available in country {}", couponName, coupon.getCountryCode());
            throw new CouponNotAvailableInCountryException(couponName, coupon.getCountryCode());
        }

        if (isCouponUsedByUserId(couponName, request)){
            log.warn("Coupon {} is already used by userId {}", couponName, request.userId());
            throw new CouponAlreadyUsedException(couponName, request.userId());
        }

        return Optional.of(request)
                .filter(_ -> areAnyCouponsAvailable(coupon))
                .map(couponUsageMapper::toEntity)
                .map(couponUsageRepository::save)
                .map(couponUsageMapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Coupon {} is not available", couponName);
                    return new CouponNotAvailableException(couponName);
                });
    }

    private boolean isCouponAvailableInCountry(Coupon coupon, HttpServletRequest httpRequest) {
        return coupon.getCountryCode().equals(countryCodeService.getCountryCode(httpRequest));
    }

    private boolean isCouponUsedByUserId(String couponName, RegisterUseRequest request) {
        return couponUsageRepository.existsByIdCouponNameAndIdUserId(couponName, request.userId());
    }

    private boolean areAnyCouponsAvailable(Coupon coupon){
        return couponUsageRepository.countByIdCouponName(coupon.getName()) < coupon.getMaxUsage();
    }
}
