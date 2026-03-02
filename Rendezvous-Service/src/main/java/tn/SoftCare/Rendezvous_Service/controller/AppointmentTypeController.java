package tn.SoftCare.Rendezvous_Service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Rendezvous_Service.entity.AppointmentType;
import tn.SoftCare.Rendezvous_Service.service.AppointmentTypeService;

import java.util.List;

@RestController
@RequestMapping("/api/appointment-types")
@CrossOrigin(origins = "http://localhost:4200") // Pour autoriser Angular
public class AppointmentTypeController {

    @Autowired
    private AppointmentTypeService service;

    @PostMapping
    public AppointmentType create(@RequestBody AppointmentType type) {
        return service.createType(type);
    }

    @GetMapping
    public List<AppointmentType> getAll() {
        return service.getAllTypes();
    }

    @GetMapping("/{id}")
    public AppointmentType getById(@PathVariable Long id) {
        return service.getTypeById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public AppointmentType update(@PathVariable Long id, @RequestBody AppointmentType type) {
        return service.updateType(id, type);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteType(id);
    }
}