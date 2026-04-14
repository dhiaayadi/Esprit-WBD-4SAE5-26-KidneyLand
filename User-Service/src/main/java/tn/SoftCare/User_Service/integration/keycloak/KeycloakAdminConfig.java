package tn.SoftCare.User_Service.integration.keycloak;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.SoftCare.User_Service.Entity.User;

@Configuration
@EnableConfigurationProperties(KeycloakAdminProperties.class)
public class KeycloakAdminConfig {

    /**
     * Admin Keycloak : uniquement le grant {@code client_credentials} (service account du client
     * configuré dans {@link KeycloakAdminProperties}), jamais le jeton de l’utilisateur qui s’inscrit.
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = "kidney.keycloak.admin.enabled", havingValue = "true", matchIfMissing = true)
    public Keycloak kidneyKeycloakAdmin(KeycloakAdminProperties properties) {
        String base = properties.getServerUrl().replaceAll("/+$", "");
        return KeycloakBuilder.builder()
                .serverUrl(base)
                .realm(properties.getRealm())
                .clientId(properties.getClientId())
                .clientSecret(properties.getClientSecret())
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .build();
    }

    /**
     * Bean enregistré ici (et non via {@code @Component}) pour que l’enregistrement se fasse
     * après {@link #kidneyKeycloakAdmin(KeycloakAdminProperties)} et éviter les courses avec
     * {@code @ConditionalOnBean(Keycloak.class)} sur un composant scanné.
     */
    @Bean
    @ConditionalOnProperty(name = "kidney.keycloak.admin.enabled", havingValue = "true", matchIfMissing = true)
    public KeycloakUserSynchronizer keycloakUserSynchronizer(
            Keycloak keycloak,
            KeycloakAdminProperties properties) {
        return new KeycloakUserSynchronizerImpl(keycloak, properties);
    }

    @Bean
    @ConditionalOnProperty(name = "kidney.keycloak.admin.enabled", havingValue = "false")
    public KeycloakUserSynchronizer noopKeycloakUserSynchronizer() {
        return new KeycloakUserSynchronizer() {
            @Override
            public void syncAfterLocalUserCreated(User user, String rawPassword) {
                // tests / désactivation explicite
            }
        };
    }
}
