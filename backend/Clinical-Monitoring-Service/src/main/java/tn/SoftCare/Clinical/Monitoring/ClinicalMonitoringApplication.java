package tn.SoftCare.Clinical.Monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ClinicalMonitoringApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicalMonitoringApplication.class, args);
	}

}
