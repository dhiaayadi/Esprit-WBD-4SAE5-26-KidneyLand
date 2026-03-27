package tn.SoftCare.User_Service.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
