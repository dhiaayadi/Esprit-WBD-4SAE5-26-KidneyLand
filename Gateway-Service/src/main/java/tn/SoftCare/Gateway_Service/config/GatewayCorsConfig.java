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
 * CORS pour le SPA Angular (ex. {@code http://localhost:4200} → Gateway {@code :8080}),
 * y compris en-têtes {@code Authorization}, {@code Content-Type}.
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
        // Origine explicite du front KidneyLand + autres ports localhost pour le dev
        config.addAllowedOrigin("http://localhost:4200");
        config.addAllowedOriginPattern("http://localhost:*");
        config.addAllowedOriginPattern("http://127.0.0.1:*");
        config.addAllowedHeader(CorsConfiguration.ALL);
        config.addAllowedHeader("Authorization");
        config.addAllowedHeader("Content-Type");
        config.setAllowedMethods(METHODS);
        config.addExposedHeader("X-User-Id");
        config.addExposedHeader("Authorization");
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
