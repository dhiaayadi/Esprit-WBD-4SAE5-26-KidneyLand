package tn.SoftCare.Rendezvous_Service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Rendezvous_Service.entity.CareRequirement;
import java.util.List; // N'oublie pas cet import

@Repository
public interface CareRequirementRepository extends JpaRepository<CareRequirement, Long> {

    // Spring comprend qu'il doit aller chercher dans l'objet appointmentType le champ id
    List<CareRequirement> findByAppointmentType_Id(Long id);

}