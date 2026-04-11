package tn.SoftCare.Hospitalization.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.SoftCare.Hospitalization.dto.BedDetailDTO;
import tn.SoftCare.Hospitalization.dto.DepartmentLayoutDTO;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.repository.DepartmentRepository;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;
    private final HospitalizationRepository hospitalizationRepository;

    // 🌟 Récupérer le plan visuel des lits
    public DepartmentLayoutDTO getDepartmentLayout(String departmentId) {
        Department dept = repository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        List<Hospitalization> activeHosp =
                hospitalizationRepository.findByDepartmentIdAndStatus(departmentId, "Admitted");

        DepartmentLayoutDTO layout = new DepartmentLayoutDTO();
        layout.setDepartmentId(dept.getId());
        layout.setDepartmentName(dept.getName());
        layout.setTotalCapacity(dept.getTotalCapacity());
        layout.setCurrentOccupancy(dept.getCurrentOccupancy());

        List<BedDetailDTO> bedDetails = new ArrayList<>();

        for (Department.Bed bed : dept.getBeds()) {
            BedDetailDTO dto = new BedDetailDTO();
            dto.setBedNumber(bed.getBedNumber());
            dto.setOccupied(bed.isOccupied());

            if (bed.isOccupied()) {
                activeHosp.stream()
                        .filter(h -> bed.getBedNumber().equals(h.getBedNumber()))
                        .findFirst()
                        .ifPresent(h -> {
                            dto.setCurrentHospitalizationId(h.getId());
                            dto.setCurrentPatientId(h.getPatientId());
                        });
            }
            bedDetails.add(dto);
        }

        layout.setBeds(bedDetails);
        return layout;
    }

    // 🔍 Recherche et tri
    public List<Department> searchAndSortDepartments(
            String name,
            String type,
            String status,
            String sortBy,
            String sortDir) {

        List<Department> departments = repository.findAll();

        return departments.stream()
                .filter(d -> name == null || d.getName().toLowerCase().contains(name.toLowerCase()))
                .filter(d -> type == null || d.getType().equalsIgnoreCase(type))
                .filter(d -> {
                    if (status == null || status.isEmpty()) return true;

                    switch (status.toLowerCase()) {
                        case "full":
                            return "Active".equalsIgnoreCase(d.getStatus()) &&
                                    d.getCurrentOccupancy() >= d.getTotalCapacity();
                        case "active":
                            return "Active".equalsIgnoreCase(d.getStatus()) &&
                                    d.getCurrentOccupancy() < d.getTotalCapacity();
                        case "inactive":
                            return "Inactive".equalsIgnoreCase(d.getStatus());
                        default:
                            return true;
                    }
                })
                .sorted(getDepartmentComparator(sortBy, sortDir))
                .collect(Collectors.toList());
    }

    private Comparator<Department> getDepartmentComparator(String sortBy, String sortDir) {
        Comparator<Department> comparator;

        if ("type".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Department::getType);
        } else if ("totalCapacity".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingInt(Department::getTotalCapacity);
        } else if ("currentOccupancy".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingInt(Department::getCurrentOccupancy);
        } else {
            comparator = Comparator.comparing(Department::getName);
        }

        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return comparator;
    }

    // ➕ Création d'un département
    public Department createDepartment(Department department) {

        if (department.getTotalCapacity() > 0 &&
                (department.getBeds() == null || department.getBeds().isEmpty())) {

            List<Department.Bed> generatedBeds = new ArrayList<>();
            int simulatedOccupancy = department.getCurrentOccupancy();

            for (int i = 1; i <= department.getTotalCapacity(); i++) {
                Department.Bed newBed = new Department.Bed();
                String formattedNumber = String.format("%02d", i);
                newBed.setBedNumber("BED-" + formattedNumber);
                newBed.setOccupied(i <= simulatedOccupancy);
                generatedBeds.add(newBed);
            }

            department.setBeds(generatedBeds);
        }

        return repository.save(department);
    }

    public List<Department> getAllDepartments() {
        return repository.findAll();
    }

    public Department getDepartmentById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public void deleteDepartment(String id) {
        repository.deleteById(id);
    }

    public Department updateDepartment(String id, Department department) {
        department.setId(id);
        return repository.save(department);
    }
}