package com.empik.msc.service;

import com.empik.msc.common.CountryCodeService;
import com.empik.msc.dto.CreateCouponRequest;
import com.empik.msc.dto.CreateCouponResponse;
import com.empik.msc.dto.RegisterUseRequest;
import com.empik.msc.dto.RegisterUseResponse;
import com.empik.msc.entity.Coupon;
import com.empik.msc.entity.CouponUsage;
import com.empik.msc.mapper.CouponMapper;
import com.empik.msc.mapper.CouponUsageMapper;
import com.empik.msc.repository.CouponRepository;
import com.empik.msc.repository.CouponUsageRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    public static final String COUPON_NAME = "COUPON";
    public static final String COUNTRY_CODE = "PL";
    public static final int MAX_USAGE = 1;
    public static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private CouponRepository couponRepository;
    @Mock
    private CouponUsageRepository couponUsageRepository;
    @Mock
    private CouponMapper couponMapper;
    @Mock
    private CouponUsageMapper couponUsageMapper;
    @Mock
    private CountryCodeService countryCodeService;
    @InjectMocks
    private CouponService couponService;


    @Test
    void createCoupon_created() {
        // given
        var request = new CreateCouponRequest(COUPON_NAME, MAX_USAGE, COUNTRY_CODE);
        var couponEntity = new Coupon();
        var response = new CreateCouponResponse(COUPON_NAME, MAX_USAGE, COUNTRY_CODE, Instant.now());
        when(couponRepository.existsByName(COUPON_NAME)).thenReturn(false);
        when(couponMapper.toEntity(request)).thenReturn(couponEntity);
        when(couponRepository.saveAndFlush(couponEntity)).thenReturn(couponEntity);
        when(couponMapper.toResponse(couponEntity)).thenReturn(response);
        // when
        var result = couponService.createCoupon(request);
        //then
        assertEquals(response, result);
    }

    @Test
    void createCoupon_duplicatedCode() {
        // given
        var request = new CreateCouponRequest(COUPON_NAME, MAX_USAGE, COUNTRY_CODE);
        when(couponRepository.existsByName(COUPON_NAME)).thenReturn(true);
        // when / then
        var result = assertThrows(CouponAlreadyExistsException.class, ()-> couponService.createCoupon(request));
        //then
        assertEquals("Coupon [%s] already exists".formatted(COUPON_NAME), result.getMessage());
    }

    @Test
    void registerUse_registered() {
        // given
        var  request = new RegisterUseRequest(COUPON_NAME, USER_ID);
        var httpRequest = mock(HttpServletRequest.class);
        var couponEntity = new Coupon();
        couponEntity.setCountryCode(COUNTRY_CODE);
        couponEntity.setMaxUsage(MAX_USAGE);
        couponEntity.setName(COUPON_NAME);
        var couponUsageEntity = new CouponUsage();
        var response = new RegisterUseResponse(COUPON_NAME, USER_ID);
        when(couponRepository.findByName(COUPON_NAME)).thenReturn(Optional.of(couponEntity));
        when(countryCodeService.getCountryCode(httpRequest)).thenReturn(COUNTRY_CODE);
        when(couponUsageRepository.existsByIdCouponNameAndIdUserId(COUPON_NAME, USER_ID)).thenReturn(false);
        when(couponUsageRepository.countByIdCouponName(COUPON_NAME)).thenReturn(0);
        when(couponUsageMapper.toEntity(request)).thenReturn(couponUsageEntity);
        when(couponUsageRepository.save(couponUsageEntity)).thenReturn(couponUsageEntity);
        when(couponUsageMapper.toResponse(couponUsageEntity)).thenReturn(response);
        // when
        var result = couponService.registerUse(request, httpRequest);
        // then
        assertEquals(response, result);
    }

    @Test
    void registerUse_couponArNorAvailable() {
        // given
        var  request = new RegisterUseRequest(COUPON_NAME, USER_ID);
        var httpRequest = mock(HttpServletRequest.class);
        var couponEntity = new Coupon();
        couponEntity.setCountryCode(COUNTRY_CODE);
        couponEntity.setMaxUsage(MAX_USAGE);
        couponEntity.setName(COUPON_NAME);
        when(couponRepository.findByName(COUPON_NAME)).thenReturn(Optional.of(couponEntity));
        when(countryCodeService.getCountryCode(httpRequest)).thenReturn(COUNTRY_CODE);
        when(couponUsageRepository.existsByIdCouponNameAndIdUserId(COUPON_NAME, USER_ID)).thenReturn(false);
        when(couponUsageRepository.countByIdCouponName(COUPON_NAME)).thenReturn(1);
        // when
        var result = assertThrows(CouponNotAvailableException.class, () -> couponService.registerUse(request, httpRequest));
        // then
        assertEquals("Coupon with name " + COUPON_NAME + " is no longer available", result.getMessage());
    }

    @Test
    void registerUse_couponAlreadyUsed() {
        // given
        var  request = new RegisterUseRequest(COUPON_NAME, USER_ID);
        var httpRequest = mock(HttpServletRequest.class);
        var couponEntity = new Coupon();
        couponEntity.setCountryCode(COUNTRY_CODE);
        couponEntity.setMaxUsage(MAX_USAGE);
        couponEntity.setName(COUPON_NAME);
        when(couponRepository.findByName(COUPON_NAME)).thenReturn(Optional.of(couponEntity));
        when(countryCodeService.getCountryCode(httpRequest)).thenReturn(COUNTRY_CODE);
        when(couponUsageRepository.existsByIdCouponNameAndIdUserId(COUPON_NAME, USER_ID)).thenReturn(true);
        // when
        var result = assertThrows(CouponAlreadyUsedException.class, () -> couponService.registerUse(request, httpRequest));
        // then
        assertEquals("Coupon with name " + COUPON_NAME + " is already used by userId " + USER_ID, result.getMessage());
    }

    @Test
    void registerUse_couponNotAvailableInCountry() {
        // given
        var  request = new RegisterUseRequest(COUPON_NAME, USER_ID);
        var httpRequest = mock(HttpServletRequest.class);
        var couponEntity = new Coupon();
        couponEntity.setCountryCode(COUNTRY_CODE);
        couponEntity.setMaxUsage(MAX_USAGE);
        couponEntity.setName(COUPON_NAME);
        when(couponRepository.findByName(COUPON_NAME)).thenReturn(Optional.of(couponEntity));
        when(countryCodeService.getCountryCode(httpRequest)).thenReturn("GB");
        // when
        var result = assertThrows(CouponNotAvailableInCountryException.class, () -> couponService.registerUse(request, httpRequest));
        // then
        assertEquals("Coupon with name " + COUPON_NAME + " is not available in your country", result.getMessage());
    }

    @Test
    void registerUse_couponNotExistAtAll() {
        // given
        var httpRequest = mock(HttpServletRequest.class);
        var  request = new RegisterUseRequest(COUPON_NAME, USER_ID);
        when(couponRepository.findByName(COUPON_NAME)).thenReturn(Optional.empty());
        // when
        var result = assertThrows(CouponNotExistException.class, () -> couponService.registerUse(request, httpRequest));
        // then
        assertEquals("Coupon with name " + COUPON_NAME + " does not exist", result.getMessage());
    }
}