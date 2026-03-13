package com.empik.msc.service;

import com.empik.msc.common.CountryCodeService;
import com.empik.msc.common.RealIpComponent;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponMapper couponMapper;
    private final CouponUsageMapper couponUsageMapper;
    private final CountryCodeService countryCodeService;

    @Transactional
    public CreateCouponResponse createCoupon(CreateCouponRequest request) {
        String couponName = request.name().toUpperCase();
        return Optional.of(request)
                .filter(req -> !couponRepository.existsByName(couponName))
                .map(couponMapper::toEntity)
                .map(couponRepository::save)
                .map(couponMapper::toResponse)
                .orElseThrow(() -> new CouponAlreadyExistsException(couponName));
    }

    @Transactional()
    public RegisterUseResponse registerUse(RegisterUseRequest request, HttpServletRequest httpRequest) {
        String couponName = request.couponName().toUpperCase();
        Coupon coupon = couponRepository
                .findByName(couponName)
                .filter(c -> c.getCountryCode().equals(countryCodeService.getCountryCode(httpRequest)))
                .orElseThrow(() -> new CouponNotExistException(couponName));

        return Optional.of(request)
                .filter(req -> !couponUsageRepository.existsByIdCouponNameAndIdUserId(couponName, req.userId()))
                .filter(req -> couponUsageRepository.countByIdCouponName(couponName) < coupon.getMaxUsage())
                .map(couponUsageMapper::toEntity)
                .map(couponUsageRepository::save)
                .map(couponUsageMapper::toResponse)
                .orElseThrow(() -> new CouponNotAvailableException(couponName));
    }
}
