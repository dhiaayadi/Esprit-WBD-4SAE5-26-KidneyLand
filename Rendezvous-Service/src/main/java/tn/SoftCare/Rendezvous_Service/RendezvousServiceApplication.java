package tn.SoftCare.Rendezvous_Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync; // Pour l'asynchrone
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableFeignClients
@EnableAsync // <--- Ajoute ceci pour la communication asynchrone
public class RendezvousServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RendezvousServiceApplication.class, args);
    }

    // Définir RestTemplate comme un Bean pour qu'il soit injectable partout
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}