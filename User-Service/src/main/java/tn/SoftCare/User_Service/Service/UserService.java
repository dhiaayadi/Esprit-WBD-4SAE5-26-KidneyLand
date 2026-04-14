package tn.SoftCare.User_Service.Service;

import lombok.RequiredArgsConstructor;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.User_Service.Entity.User;
import tn.SoftCare.User_Service.Repository.UserRepository;
import tn.SoftCare.User_Service.Dto.LoginResponse;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import java.util.Map;
import jakarta.ws.rs.core.Response;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    @Value("${kidney.keycloak.admin.server-url:http://localhost:8180}")
    private String serverUrl;

    @Value("${kidney.keycloak.admin.client-id:gateway}")
    private String clientId;

    @Value("${kidney.keycloak.admin.client-secret:secret}")
    private String clientSecret;

    @Value("${kidney.keycloak.admin.realm:kidney_realm}")
    private String realm;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
    }

    @Transactional(rollbackFor = Exception.class)
    public User createUser(User user) {
        userRepository.findByEmail(user.getEmail()).ifPresent(u -> {
            throw new IllegalArgumentException("Un compte existe déjà avec cet e-mail.");
        });
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est requis.");
        }
        
        String rawPassword = user.getPassword();
        User saved = userRepository.save(user);
        userRepository.flush();
        
        try {
            Keycloak keycloak = KeycloakBuilder.builder()
                    .serverUrl(serverUrl)
                    .realm(realm)
                    .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .build();

            UserRepresentation kcUser = new UserRepresentation();
            kcUser.setUsername(saved.getUsername() != null ? saved.getUsername() : saved.getEmail());
            kcUser.setEmail(saved.getEmail());
            kcUser.setEnabled(true);
            kcUser.setEmailVerified(true);
            
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(rawPassword);
            credential.setTemporary(false);
            kcUser.setCredentials(Collections.singletonList(credential));

            Response response = keycloak.realm(realm).users().create(kcUser);
            if (response.getStatus() != 201) {
                String errorInfo = response.readEntity(String.class);
                throw new RuntimeException("Erreur lors de la création dans Keycloak. Status: " + response.getStatus() + ". Details: " + errorInfo);
            }
        } catch (Exception e) {
            throw new RuntimeException("Échec de synchronisation Keycloak : " + e.getMessage(), e);
        }
        
        return saved;
    }

    @Transactional
    public User updateUser(Long id, User patch) {
        User existing = getUserById(id);
        if (patch.getUsername() != null) {
            existing.setUsername(patch.getUsername());
        }
        if (patch.getEmail() != null && !patch.getEmail().equals(existing.getEmail())) {
            userRepository.findByEmail(patch.getEmail()).ifPresent(u -> {
                throw new IllegalArgumentException("Cet e-mail est déjà utilisé.");
            });
            existing.setEmail(patch.getEmail());
        }
        if (patch.getPassword() != null && !patch.getPassword().isBlank()) {
            existing.setPassword(patch.getPassword());
        }
        if (patch.getRole() != null) {
            existing.setRole(patch.getRole());
        }
        return userRepository.save(existing);
    }

    public LoginResponse login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou mot de passe incorrect."));
        
        // On vérifie le mot de passe local d'abord (optionnel si on fait confiance à Keycloak)
        if (user.getPassword() == null || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
        }

        try {
            // Appel au endpoint token de Keycloak pour obtenir un JWT
            String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("grant_type", "password");
            map.add("client_id", clientId);
            map.add("client_secret", clientSecret);
            map.add("username", email);
            map.add("password", password);
            map.add("scope", "openid");
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            ResponseEntity<java.util.Map> response = restTemplate.postForEntity(tokenUrl, request, java.util.Map.class);
            
            System.out.println("Keycloak Login Response for " + email + ": " + response.getStatusCode());
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String accessToken = (String) response.getBody().get("access_token");
                String tokenType = (String) response.getBody().get("token_type");
                System.out.println("Token fetched successfully (len: " + (accessToken != null ? accessToken.length() : "0") + ")");
                
                return LoginResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole() != null ? user.getRole().name() : null)
                        .accessToken(accessToken)
                        .tokenType(tokenType)
                        .build();
            } else {
                throw new RuntimeException("Impossible d'obtenir un jeton d'accès.");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur d'authentification Keycloak : " + e.getMessage());
        }
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
