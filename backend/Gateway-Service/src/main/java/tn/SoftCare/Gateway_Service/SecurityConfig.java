package tn.SoftCare.Gateway_Service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // Désactive CSRF pour autoriser les requêtes POST/PUT sans jeton (Token)
                .csrf(csrf -> csrf.disable())

                // Autorise toutes les requêtes vers vos microservices sans authentification
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll()
                )

                // Supprime la redirection vers la page de login HTML que vous avez reçue
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .build();
    }
}