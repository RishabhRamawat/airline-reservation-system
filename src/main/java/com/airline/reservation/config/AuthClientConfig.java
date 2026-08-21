package com.airline.reservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration for the Authentication Microservice REST client.
 */
@Configuration
public class AuthClientConfig {

    @Value("${auth.service.url:https://authentication-dxum.onrender.com}")
    private String authServiceUrl;

    @Bean
    public RestClient authRestClient() {
        return RestClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }
}
