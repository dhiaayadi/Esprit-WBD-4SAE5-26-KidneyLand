package tn.SoftCare.Rendezvous_Service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200") // Autorise Angular
public class AppointmentController {

    @Autowired
    private AppointmentService service;

    // 1. Créer un nouveau rendez-vous
    @PostMapping
    public ResponseEntity<Appointment> create(@RequestBody Appointment appointment) {
        return ResponseEntity.ok(service.createAppointment(appointment));
    }

    // 2. Récupérer tous les rendez-vous
    @GetMapping
    public List<Appointment> getAll() {
        return service.getAllAppointments();
    }

    // 3. Récupérer un seul rendez-vous par son ID
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getById(@PathVariable Long id) {
        return service.getAppointmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. Mettre à jour COMPLÈTEMENT un rendez-vous (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> update(@PathVariable Long id, @RequestBody Appointment appointment) {
        Appointment updated = service.updateAppointment(id, appointment);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Appointment> updatePartial(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        // 1. Chercher le rendez-vous existant en base
        return service.getAppointmentById(id).map(appointment -> {

            // 2. Si la map contient la date, on la met à jour
            if (updates.containsKey("appointmentDateTime")) {
                String dateStr = (String) updates.get("appointmentDateTime");
                // Format attendu d'Angular : 2026-02-26T18:47:00
                appointment.setAppointmentDateTime(java.time.LocalDateTime.parse(dateStr));
            }

            // 3. Si la map contient le statut (ex: pour passer à COMPLETED)
            if (updates.containsKey("status")) {
                appointment.setStatus(updates.get("status").toString());
            }

            // 4. Sauvegarder l'objet complet mis à jour via le service
            Appointment updated = service.updateAppointment(id, appointment);
            return ResponseEntity.ok(updated);

        }).orElse(ResponseEntity.notFound().build());
    }


    // 6. Supprimer un rendez-vous
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/paged")
    public ResponseEntity<Page<Appointment>> getPaged(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "appointmentDateTime,desc") String sort
    ) {
        // 1. Gestion dynamique du tri (ex: "patientName,asc")
        String[] sortParts = sort.split(",");
        Sort sorting = Sort.by(Sort.Direction.fromString(sortParts[1]), sortParts[0]);

        // 2. Création de la requête de pagination
        Pageable pageable = PageRequest.of(page, size, sorting);

        // 3. Récupération des données
        return ResponseEntity.ok(service.getAppointmentsPaged(search, pageable));
    }
}