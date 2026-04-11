package tn.SoftCare.Clinical.Monitoring;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableFeignClients(basePackages = "tn.SoftCare.Clinical.Monitoring.client") // 🌟 Indiquez le package de vos clients
public class ClinicalMonitoringApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicalMonitoringApplication.class, args);
	}

}
