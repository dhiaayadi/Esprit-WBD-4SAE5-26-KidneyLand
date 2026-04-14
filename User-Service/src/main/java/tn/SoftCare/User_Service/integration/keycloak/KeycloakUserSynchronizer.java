package tn.SoftCare.User_Service.integration.keycloak;

import tn.SoftCare.User_Service.Entity.User;

/**
 * Provisions the same user in Keycloak after persistence in MySQL (dual-write).
 */
public interface KeycloakUserSynchronizer {

    /**
     * @param user         persisted entity (id assigned)
     * @param rawPassword  plain password (never logged)
     */
    void syncAfterLocalUserCreated(User user, String rawPassword);
}
