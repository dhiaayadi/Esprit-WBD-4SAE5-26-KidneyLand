package tn.SoftCare.User.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.SoftCare.User.Entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Méthode "Métier" utile pour le login plus tard
    Optional<User> findByEmail(String email);
}