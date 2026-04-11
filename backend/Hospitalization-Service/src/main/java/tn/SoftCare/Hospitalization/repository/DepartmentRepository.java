package tn.SoftCare.Hospitalization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.SoftCare.Hospitalization.model.Department;
public interface DepartmentRepository extends JpaRepository<Department, String> {
}