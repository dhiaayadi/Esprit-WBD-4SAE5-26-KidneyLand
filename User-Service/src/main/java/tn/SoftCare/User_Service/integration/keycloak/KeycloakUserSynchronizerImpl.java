package tn.SoftCare.User_Service.integration.keycloak;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import tn.SoftCare.User_Service.Entity.User;

import java.net.URI;
import java.util.Collections;
import java.util.List;

/**
 * Implémentation utilisée via {@link KeycloakAdminConfig} (bean explicite, pas {@code @Component})
 * pour garantir l’ordre d’initialisation après le bean {@link Keycloak}.
 */
public class KeycloakUserSynchronizerImpl implements KeycloakUserSynchronizer {

    private final Keycloak keycloak;
    private final KeycloakAdminProperties properties;

    public KeycloakUserSynchronizerImpl(Keycloak keycloak, KeycloakAdminProperties properties) {
        this.keycloak = keycloak;
        this.properties = properties;
    }

    @Override
    public void syncAfterLocalUserCreated(User user, String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException("Mot de passe vide : synchronisation Keycloak impossible.");
        }
        RealmResource realm = keycloak.realm(properties.getRealm());
        RoleRepresentation realmRole = ensureDefaultRealmRole(realm);

        UserRepresentation rep = new UserRepresentation();
        rep.setUsername(user.getEmail());
        rep.setEmail(user.getEmail());
        rep.setEnabled(true);
        rep.setEmailVerified(false);

        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(rawPassword);
        cred.setTemporary(false);
        rep.setCredentials(Collections.singletonList(cred));

        UsersResource users = realm.users();
        try (Response response = users.create(rep)) {
            int status = response.getStatus();
            if (status == Response.Status.CONFLICT.getStatusCode()) {
                throw new IllegalStateException("Un utilisateur avec cet e-mail existe déjà dans Keycloak.");
            }
            if (status != Response.Status.CREATED.getStatusCode()) {
                throw new IllegalStateException(
                        "Keycloak a refusé la création utilisateur (HTTP " + status + ").");
            }
            URI location = response.getLocation();
            if (location == null) {
                throw new IllegalStateException("Keycloak n'a pas renvoyé l'URL de l'utilisateur créé.");
            }
            String path = location.getPath();
            String userId = path.substring(path.lastIndexOf('/') + 1);
            users.get(userId).roles().realmLevel().add(List.of(realmRole));
        }
    }

    private RoleRepresentation ensureDefaultRealmRole(RealmResource realm) {
        String roleName = properties.getDefaultRealmRole();
        try {
            return realm.roles().get(roleName).toRepresentation();
        } catch (NotFoundException e) {
            RoleRepresentation created = new RoleRepresentation();
            created.setName(roleName);
            created.setDescription("KidneyLand default realm role");
            realm.roles().create(created);
            return realm.roles().get(roleName).toRepresentation();
        }
    }
}
