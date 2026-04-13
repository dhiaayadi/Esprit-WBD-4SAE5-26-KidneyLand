package tn.SoftCare.Rendezvous_Service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration(proxyBeanMethods = false)
public class HttpClientConfig {

    /**
     * Static factory avoids early initialization issues with Spring Cloud LoadBalancer
     * {@code BeanPostProcessor} wiring (see {@code lbRestClientPostProcessor} logs).
     */
    @Bean
    public static RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
