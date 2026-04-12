package tn.SoftCare.Rendezvous_Service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")

public class AppointmentController {

    private final AppointmentService appointmentService;


    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    private static Optional<Long> parseUserId(String header) {
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(header.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private boolean canAccessAppointment(Appointment a, Long userId) {
        if (userId == null) {
            return true;
        }
        return a.getUserId() != null && a.getUserId().equals(userId);
    }

    @PostMapping
    public ResponseEntity<?> addAppointment(
            @RequestBody Appointment appointment,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        try {
            parseUserId(xUserId).ifPresent(appointment::setUserId);
            Appointment savedAppointment = appointmentService.addAppointment(appointment);
            return new ResponseEntity<>(savedAppointment, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        Optional<Long> uid = parseUserId(xUserId);
        List<Appointment> list = uid.map(appointmentService::getAppointmentsForUser)
                .orElseGet(appointmentService::getAllAppointments);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        try {
            Appointment a = appointmentService.getAppointmentById(id);
            Long uid = parseUserId(xUserId).orElse(null);
            if (!canAccessAppointment(a, uid)) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(a, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(
            @PathVariable Long id,
            @RequestBody Appointment appointment,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        try {
            Appointment existing = appointmentService.getAppointmentById(id);
            Long uid = parseUserId(xUserId).orElse(null);
            if (!canAccessAppointment(existing, uid)) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
            parseUserId(xUserId).ifPresent(appointment::setUserId);
            Appointment updated = appointmentService.updateAppointment(id, appointment);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        try {
            Appointment existing = appointmentService.getAppointmentById(id);
            Long uid = parseUserId(xUserId).orElse(null);
            if (!canAccessAppointment(existing, uid)) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
            appointmentService.deleteAppointment(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/search/patient/{nom}")
    public ResponseEntity<List<Appointment>> getByPatient(@PathVariable String nom) {
        List<Appointment> list = appointmentService.getAppointmentsByPatient(nom);
        if(list.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }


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
        String response = restTemplate.getForObject("https://jsonplaceholder.typicode.com/todos/1", String.class);
        return ResponseEntity.ok("Réponse du service externe : " + response);
    }
}