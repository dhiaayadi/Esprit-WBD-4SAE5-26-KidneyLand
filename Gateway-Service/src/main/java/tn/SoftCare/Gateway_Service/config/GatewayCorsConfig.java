package tn.SoftCare.Gateway_Service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Ensures CORS (including OPTIONS preflight) works for browsers hitting the Gateway
 * (e.g. Angular on http://localhost:4200 → http://localhost:8080).
 * <p>
 * Property-based {@code spring.cloud.gateway.globalcors.*} often fails to bind from
 * {@code .properties} for map keys like {@code [/**]}, so this filter is the reliable fix.
 */
@Configuration
public class GatewayCorsConfig {

    private static final List<String> METHODS = Arrays.asList(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD");

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public CorsWebFilter gatewayCorsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(false);
        config.addAllowedOriginPattern("http://localhost:*");
        config.addAllowedOriginPattern("http://127.0.0.1:*");
        config.addAllowedHeader(CorsConfiguration.ALL);
        config.setAllowedMethods(METHODS);
        config.addExposedHeader("X-User-Id");
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
