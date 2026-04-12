package tn.SoftCare.Patient_Service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate; // Import de RabbitMQ
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Patient_Service.config.RabbitMQConfig; // Import de ta configuration
import tn.SoftCare.Patient_Service.entity.Patient;
import tn.SoftCare.Patient_Service.service.PatientService;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // Ajout de l'outil pour communiquer avec RabbitMQ
    private final RabbitTemplate rabbitTemplate;

    @PostMapping
    public ResponseEntity<Patient> createPatient(@RequestBody Patient patient) {
        // 1. On sauvegarde d'abord le patient dans la base de données MySQL
        Patient savedPatient = patientService.createPatient(patient);

        // 2. On prépare et on envoie le message à RabbitMQ
        // (J'utilise getFirstName() en exemple, tu peux adapter selon les vrais attributs de ton entité)
        String message = "Nouveau patient créé dans le système. Nom : " + savedPatient.getFirstName() + " | ID : " + savedPatient.getId();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, message);

        System.out.println("✅ Message envoyé à RabbitMQ : " + message);

        // 3. On retourne la réponse HTTP 201 CREATED avec le patient sauvegardé
        return new ResponseEntity<>(savedPatient, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
        return ResponseEntity.ok(patientService.updatePatient(id, patient));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}