package com.empik.msc.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class CountryCodeService {

    private final RealIpComponent realIpComponent;
    private final WebClient webClient;

    public String getCountryCode(HttpServletRequest request) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("{ip}")
                            .queryParam("fields", "countryCode")
                            .build(realIpComponent.extractClientIp(request)))
                    .retrieve()
                    .bodyToMono(IpApiResponse.class)
                    .map(IpApiResponse::countryCode)
                    .block();
        } catch (Exception e) {
            log.warn("Failed to retrieve country code for request: {}", request, e);
            return "";
        }
    }
}
