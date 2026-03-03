package tn.softcare.collaborationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.enums.ReferenceType;

import java.util.List;

public interface ContextualCommentRepository extends JpaRepository<ContextualComment, Long> {

    List<ContextualComment> findByReferenceTypeAndReferenceIdOrderByCreatedAtAsc(
            ReferenceType referenceType,
            String referenceId);

    List<ContextualComment> findByMedicalRecordIdOrderByCreatedAtAsc(Long medicalRecordId);

    List<ContextualComment> findByCreatedByDoctorId(Long doctorId);

    long countByMedicalRecordId(Long medicalRecordId);
}
