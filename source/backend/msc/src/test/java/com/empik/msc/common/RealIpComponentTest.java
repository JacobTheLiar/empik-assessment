package com.empik.msc.common;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RealIpComponentTest {

    public static final String X_FORWARDED_FOR = "X-Forwarded-For";
    public static final String X_REAL_IP = "X-Real-IP";
    public static final String IP = "203.0.113.1";

    @Mock
    private HttpServletRequest request;

    private final RealIpComponent component = new RealIpComponent();

    @Test
    void extractsFirstIpFromXForwardedFor_whenHeaderContainsMultipleIps() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn(IP+", 198.51.100.2, 192.0.2.3");
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }

    @Test
    void trimsAndReturnsSingleIpFromXForwardedFor() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn("  "+IP+"  ");
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }

    @Test
    void returnsXRealIp_whenXForwardedForIsMissingOrBlank() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn(null);
        when(request.getHeader(X_REAL_IP)).thenReturn(" "+IP+" ");
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }

    @Test
    void returnsRemoteAddr_whenNoForwardHeadersPresent() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn(null);
        when(request.getHeader(X_REAL_IP)).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn(IP);
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }

    @Test
    void ignoresBlankXForwardedFor_andUsesXRealIp() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn("   ");
        when(request.getHeader(X_REAL_IP)).thenReturn(IP);
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }

    @Test
    void ignoresBlankXRealIp_andUsesRemoteAddr() {
        // given
        when(request.getHeader(X_FORWARDED_FOR)).thenReturn(null);
        when(request.getHeader(X_REAL_IP)).thenReturn("  ");
        when(request.getRemoteAddr()).thenReturn(IP);
        // when
        String result = component.extractClientIp(request);
        // then
        assertThat(result).isEqualTo(IP);
    }
}