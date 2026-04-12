package tn.SoftCare.User_Service.Controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.User_Service.Entity.User;
import tn.SoftCare.User_Service.Service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final Environment env;

    @GetMapping
    public List<User> getAllUsers() {
        System.out.println("Requête GET traitée par l'instance User-Service sur le port : "
                + env.getProperty("local.server.port"));
        return userService.getAllUsers();
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
