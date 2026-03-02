package tn.SoftCare.Hospitalization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Hospitalization.model.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, String> {
}