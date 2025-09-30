package com.example.leonparse.config;

import feign.Retryer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class LeonFeignClientConfig {

    @Value("${leon.feign.retryer.period-ms}")
    private int retryerPeriod;

    @Value("${leon.feign.retryer.max-period-ms}")
    private int retryerMaxPeriod;

    @Value("${leon.feign.retryer.max-attempts}")
    private int retryerMaxAttempts;

    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(retryerPeriod, retryerMaxPeriod, retryerMaxAttempts);
    }
}
