package tn.SoftCare.User_Service.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.User_Service.Entity.User;
import tn.SoftCare.User_Service.Repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
    }

    public User createUser(User user) {
        userRepository.findByEmail(user.getEmail()).ifPresent(u -> {
            throw new IllegalArgumentException("Un compte existe déjà avec cet e-mail.");
        });
        return userRepository.save(user);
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

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou mot de passe incorrect."));
        if (user.getPassword() == null || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
        }
        return user;
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
