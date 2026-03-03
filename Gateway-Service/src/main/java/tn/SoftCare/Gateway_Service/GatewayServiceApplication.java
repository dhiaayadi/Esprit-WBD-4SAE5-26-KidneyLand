package tn.SoftCare.Gateway_Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(GatewayServiceApplication.class);
        // On force le mode REAFTIF pour la Gateway
        app.setWebApplicationType(WebApplicationType.REACTIVE);
        app.run(args);
    }
}