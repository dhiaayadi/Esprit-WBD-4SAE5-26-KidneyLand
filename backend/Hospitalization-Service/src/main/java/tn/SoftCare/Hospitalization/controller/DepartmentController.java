package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.service.DepartmentService;

import java.util.List;
@RestController
@RequestMapping("/departments")
//@RequiredArgsConstructor
public class DepartmentController {
    @Autowired
    private  DepartmentService service;

    @PostMapping
    public ResponseEntity<Department> createDepartment(@RequestBody Department department) {
        return ResponseEntity.ok(service.createDepartment(department));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable String id, @RequestBody Department department) {
        return ResponseEntity.ok(service.updateDepartment(id, department));
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(service.getAllDepartments());
    }
    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartment(@PathVariable String id) {
        return ResponseEntity.ok(service.getDepartmentById(id));
    }
    @DeleteMapping("/{id}")
    public void deleteDepartment(@PathVariable String id) {
      service.deleteDepartment(id);
    }
    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartments(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "name") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir) {

        List<Department> results = service.searchAndSortDepartments(name, type, status, sortBy, sortDir);
        return ResponseEntity.ok(results);
    }
    @GetMapping("/{id}/layout")
    public ResponseEntity<tn.SoftCare.Hospitalization.dto.DepartmentLayoutDTO> getDepartmentLayout(@PathVariable String id) {
        return ResponseEntity.ok(service.getDepartmentLayout(id));
    }
}
