package tn.SoftCare.Hospitalization.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.Hospitalization.config.RabbitMQConfig;
import tn.SoftCare.Hospitalization.model.HospitalizationRecord;
import tn.SoftCare.Hospitalization.repository.HospitalizationRecordRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HospitalizationRecordService {

    private final HospitalizationRecordRepository repository;
    private final RabbitTemplate rabbitTemplate;

    /* =======================================================
       🏥 ADMIT PATIENT
    ======================================================= */
    public HospitalizationRecord admitPatient(HospitalizationRecord record) {

        // 1. Vérifier si le patient est déjà admis
        repository.findByPatientIdAndStatusIgnoreCase(record.getPatientId(), "Admitted")
                .ifPresent(h -> {
                    throw new RuntimeException("Patient is already admitted!");
                });

        // 2. Vérifier si le lit demandé est déjà occupé dans ce département
        boolean isBedOccupied = repository.existsByDepartmentNameAndBedNumberAndStatusIgnoreCase(
                record.getDepartmentName(),
                record.getBedNumber(),
                "Admitted"
        );

        if (isBedOccupied) {
            throw new RuntimeException("Bed " + record.getBedNumber() + " is already occupied in " + record.getDepartmentName());
        }

        // 3. Procéder à l'admission
        record.setAdmissionDate(LocalDateTime.now());
        record.setStatus("Admitted");

        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, "ADMISSION:" + record.getId());
        } catch (Exception e) {
            // RabbitMQ not available, continue without messaging
        }

        return repository.save(record);
    }

    /* =======================================================
       🔄 TRANSFER PATIENT BED
    ======================================================= */
    public HospitalizationRecord transferPatientBed(String recordId, String targetDepartment, String targetBedNumber) {

        HospitalizationRecord record = repository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Hospitalization record not found"));

        if (!"Admitted".equalsIgnoreCase(record.getStatus())) {
            throw new RuntimeException("Patient is not currently admitted.");
        }

        // Vérifier si le nouveau lit est libre
        boolean isTargetBedOccupied = repository.existsByDepartmentNameAndBedNumberAndStatusIgnoreCase(
                targetDepartment,
                targetBedNumber,
                "Admitted"
        );

        if (isTargetBedOccupied) {
            throw new RuntimeException("Target bed is already occupied!");
        }

        // Historiser le transfert dans les rapports imbriqués
        HospitalizationRecord.ReportDetail transferReport = new HospitalizationRecord.ReportDetail();
        transferReport.setReportDate(LocalDateTime.now());
        transferReport.setDiagnosis("SYSTEM TRANSFER");
        transferReport.setNotes("Transferred from " + record.getDepartmentName() + " (Bed " + record.getBedNumber() + ") to " + targetDepartment + " (Bed " + targetBedNumber + ")");
        transferReport.setCreatedByUserId("SYSTEM");

        if (record.getReports() == null) {
            record.setReports(new ArrayList<>());
        }
        record.getReports().add(transferReport);

        // Mettre à jour la localisation
        record.setDepartmentName(targetDepartment);
        record.setBedNumber(targetBedNumber);

        return repository.save(record);
    }

    /* =======================================================
       🚪 DISCHARGE PATIENT
    ======================================================= */
    public HospitalizationRecord dischargePatient(String recordId) {

        HospitalizationRecord record = repository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Hospitalization record not found"));

        if ("Discharged".equalsIgnoreCase(record.getStatus())) {
            return record; // Déjà sorti
        }

        record.setDischargeDate(LocalDateTime.now());
        record.setStatus("Discharged");

        // Calcul de la durée du séjour
        if (record.getAdmissionDate() != null) {
            long days = ChronoUnit.DAYS.between(
                    record.getAdmissionDate().toLocalDate(),
                    record.getDischargeDate().toLocalDate());
            record.setTotalStayDays(days <= 0 ? 1 : days);
        }

        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, "DISCHARGE:" + record.getId());
        } catch (Exception e) {
            // RabbitMQ not available
        }

        return repository.save(record);
    }

    /* =======================================================
       🗑️ DELETE RECORD
    ======================================================= */
    public void deleteHospitalization(String id){
        // La suppression est devenue ultra simple, pas besoin de libérer les lits !
        // Si le document est supprimé, le lit devient automatiquement libre car la requête 'existsBy...' renverra false.
        repository.deleteById(id);
    }
    /* =======================================================
       📋 LECTURE & RECHERCHE (CRUD de base)
    ======================================================= */

    public List<HospitalizationRecord> getAllHospitalizations() {
        return repository.findAll();
    }

    public HospitalizationRecord getHospitalizationById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization record not found with id: " + id));
    }

    public List<HospitalizationRecord> getByPatientId(String patientId) {
        return repository.findByPatientId(patientId);
    }
}