package tn.SoftCare.Hospitalization.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.repository.DepartmentRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;

    // On remplace MongoTemplate par EntityManager pour les requêtes complexes en SQL
    @PersistenceContext
    private EntityManager entityManager;

    public List<Department> searchAndSortDepartments(
            String name,
            String type,
            String status,
            String sortBy,
            String sortDir) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Department> query = cb.createQuery(Department.class);
        Root<Department> root = query.from(Department.class);

        List<Predicate> predicates = new ArrayList<>();

        // 1. Filtres dynamiques classiques
        if (name != null && !name.trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }
        if (type != null && !type.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("type"), type));
        }

        // 2. GESTION INTELLIGENTE DU STATUT (Active / Inactive / Full)
        if ("Full".equalsIgnoreCase(status)) {
            predicates.add(cb.equal(root.get("status"), "Active"));
            // Comparaison SQL : currentOccupancy >= totalCapacity
            predicates.add(cb.greaterThanOrEqualTo(root.get("currentOccupancy"), root.get("totalCapacity")));

        } else if ("Active".equalsIgnoreCase(status)) {
            predicates.add(cb.equal(root.get("status"), "Active"));
            // S'il cherche "Active", on exclut ceux qui sont "Full" (currentOccupancy < totalCapacity)
            predicates.add(cb.lessThan(root.get("currentOccupancy"), root.get("totalCapacity")));

        } else if ("Inactive".equalsIgnoreCase(status)) {
            predicates.add(cb.equal(root.get("status"), "Inactive"));
        }

        // Appliquer les filtres
        if (!predicates.isEmpty()) {
            query.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        // 3. Tri dynamique
        String sortProperty = (sortBy != null && !sortBy.trim().isEmpty()) ? sortBy : "name";
        if ("desc".equalsIgnoreCase(sortDir)) {
            query.orderBy(cb.desc(root.get(sortProperty)));
        } else {
            query.orderBy(cb.asc(root.get(sortProperty)));
        }

        // 4. Exécution
        TypedQuery<Department> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    // Create a new Department
    public Department createDepartment(Department department) {

        if (department.getTotalCapacity() > 0 &&
                (department.getBeds() == null || department.getBeds().isEmpty())) {

            List<Department.Bed> generatedBeds = new ArrayList<>();
            int simulatedOccupancy = department.getCurrentOccupancy();

            for (int i = 1; i <= department.getTotalCapacity(); i++) {
                Department.Bed newBed = new Department.Bed();
                String formattedNumber = String.format("%02d", i);
                newBed.setBedNumber("BED-" + formattedNumber);

                if (i <= simulatedOccupancy) {
                    newBed.setOccupied(true); // Verrouillé
                } else {
                    newBed.setOccupied(false); // Libre
                }

                generatedBeds.add(newBed);
            }

            department.setBeds(generatedBeds);
        }

        return repository.save(department);
    }

    // Get all departments
    public List<Department> getAllDepartments() {
        return repository.findAll();
    }

    public Department getDepartmentById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public void DeleteDepartment(String id) {
        repository.deleteById(id);
    }

    public Department updateDepartment(String id, Department department) {
        department.setId(id);
        return repository.save(department);
    }
}