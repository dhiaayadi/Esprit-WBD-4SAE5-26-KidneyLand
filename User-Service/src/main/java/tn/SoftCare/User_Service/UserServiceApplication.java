package tn.SoftCare.User_Service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import tn.SoftCare.User_Service.Entity.Enum.Role;
import tn.SoftCare.User_Service.Entity.User;
import tn.SoftCare.User_Service.Repository.UserRepository;
import java.util.List;

@EnableDiscoveryClient
@SpringBootApplication
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(UserRepository userRepository) {
		return args -> {
			if (userRepository.count() == 0) {
				try {
					User admin = new User(null, "AdminUser", "admin@softcare.tn", "password", Role.ADMIN);
					User user1 = new User(null, "Alice", "alice@softcare.tn", "password", Role.USER);
					User user2 = new User(null, "Bob", "bob@softcare.tn", "password", Role.USER);
					userRepository.saveAll(List.of(admin, user1, user2));
					System.out.println("Test data injected successfully.");
				} catch (Exception e) {
					System.out.println("Data already exists or injection failed: " + e.getMessage());
				}
			} else {
				System.out.println("Database already contains data. Skipping injection.");
			}
		};
	}

}
