package tn.SoftCare.Hospitalization;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
<<<<<<< HEAD
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients // C'est cette ligne qui active la magie de Feign !
public class HospitalizationApplication {
    public static void main(String[] args) {
        SpringApplication.run(HospitalizationApplication.class, args);
    }
}
=======

@SpringBootApplication
public class HospitalizationApplication {

	public static void main(String[] args) {
		SpringApplication.run(HospitalizationApplication.class, args);
	}

}
>>>>>>> origin/Hospitalization
