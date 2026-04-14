package tn.SoftCare.User_Service.integration.keycloak;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "kidney.keycloak.admin")
public class KeycloakAdminProperties {

    /**
     * When false (e.g. tests), Keycloak sync is skipped.
     */
    private boolean enabled = true;

    private String serverUrl = "http://localhost:8180";

    private String realm = "kidney_realm";

    /** Confidential client in {@code kidney_realm} with service account + manage-users. */
    private String clientId = "kidney-user-sync";

    private String clientSecret = "changeme";

    /** Realm role assigned to every new user (must exist or will be created). */
    private String defaultRealmRole = "USER";
}
