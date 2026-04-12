package tn.SoftCare.User_Service.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.User_Service.Entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
