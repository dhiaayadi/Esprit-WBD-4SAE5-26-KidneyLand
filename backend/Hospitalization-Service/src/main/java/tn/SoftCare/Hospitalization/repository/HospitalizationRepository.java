package tn.SoftCare.Hospitalization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Hospitalization.entity.HospitalizationRecord;

@Repository
public interface HospitalizationRepository extends JpaRepository<HospitalizationRecord, Long> {
}