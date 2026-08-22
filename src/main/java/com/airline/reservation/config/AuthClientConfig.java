package com.airline.reservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configuration for the Authentication Microservice REST client.
 */
@Configuration
public class AuthClientConfig {

    @Value("${auth-service.base-url:https://authentication-dxum.onrender.com}")
    private String authServiceBaseUrl;

    @Value("${auth-service.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${auth-service.read-timeout:10000}")
    private int readTimeout;

    @Bean
    public RestClient authRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
        factory.setReadTimeout(Duration.ofMillis(readTimeout));

        return RestClient.builder()
                .baseUrl(authServiceBaseUrl)
                .requestFactory(factory)
                .build();
    }
}
