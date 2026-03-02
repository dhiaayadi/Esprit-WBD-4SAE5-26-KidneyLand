package tn.SoftCare.Rendezvous_Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// 👇 C'EST CETTE LIGNE QUI MANQUAIT !
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class RendezvousServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RendezvousServiceApplication.class, args);
    }

}