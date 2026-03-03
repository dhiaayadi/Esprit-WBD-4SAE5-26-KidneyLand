package tn.SoftCare.Rendezvous_Service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
// J'ai retiré @RequiredArgsConstructor ici pour le faire à la main
public class AppointmentController {

    private final AppointmentService appointmentService;

    // --- AJOUT DU CONSTRUCTEUR MANUEL ---
    // Cela corrige l'erreur "variable not initialized"
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    // ------------------------------------

    // 1. Ajouter un rendez-vous
    @PostMapping
    public ResponseEntity<?> addAppointment(@RequestBody Appointment appointment) {
        try {
            // 1. On enregistre le rendez-vous (Synchrone)
            Appointment savedAppointment = appointmentService.addAppointment(appointment);

            // 2. On lance la notification (Asynchrone)
            // Le service va exécuter ça en arrière-plan sans faire attendre Postman
            appointmentService.envoyerNotificationAsync(savedAppointment.getNomPatient());

            return new ResponseEntity<>(savedAppointment, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Récupérer tous les rendez-vous
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return new ResponseEntity<>(appointmentService.getAllAppointments(), HttpStatus.OK);
    }

    // 3. Récupérer un rendez-vous par ID
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        try {
            return new ResponseEntity<>(appointmentService.getAppointmentById(id), HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 4. Modifier un rendez-vous
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        try {
            Appointment updated = appointmentService.updateAppointment(id, appointment);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 5. Supprimer un rendez-vous
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        try {
            appointmentService.deleteAppointment(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 6. Rechercher par nom de patient
    @GetMapping("/search/patient/{nom}")
    public ResponseEntity<List<Appointment>> getByPatient(@PathVariable String nom) {
        List<Appointment> list = appointmentService.getAppointmentsByPatient(nom);
        if(list.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    // 7. Rechercher par statut
    @GetMapping("/search/statut/{statut}")
    public ResponseEntity<List<Appointment>> getByStatut(@PathVariable String statut) {
        List<Appointment> list = appointmentService.getAppointmentsByStatut(statut);
        if(list.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }
    @GetMapping("/test-communication")
    public ResponseEntity<String> testComm() {
        RestTemplate restTemplate = new RestTemplate();
        // On appelle une API externe gratuite pour prouver que le service peut sortir de sa bulle
        String response = restTemplate.getForObject("https://jsonplaceholder.typicode.com/todos/1", String.class);
        return ResponseEntity.ok("Réponse du service externe : " + response);
    }
}