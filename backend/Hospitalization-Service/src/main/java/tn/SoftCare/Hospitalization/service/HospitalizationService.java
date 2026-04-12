package tn.SoftCare.Hospitalization.service;

import lombok.RequiredArgsConstructor;
<<<<<<< HEAD
import org.springframework.stereotype.Service;
import tn.SoftCare.Hospitalization.client.PatientRestClient;
import tn.SoftCare.Hospitalization.dto.PatientDTO;
import tn.SoftCare.Hospitalization.entity.HospitalizationRecord;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;

@Service
@RequiredArgsConstructor
public class HospitalizationService {

    private final HospitalizationRepository repo;
    private final PatientRestClient patientClient; // On injecte notre pont de communication

    // Exemple de méthode qui utilise Feign
    public String getHospitalizationDetails(Long hospId) {
        // 1. On cherche l'hospitalisation dans notre propre base MySQL
        HospitalizationRecord hosp = repo.findById(hospId)
                .orElseThrow(() -> new RuntimeException("Hospitalisation introuvable"));

        // 2. On appelle le microservice Patient via Feign
        PatientDTO patient = patientClient.getPatientById(hosp.getPatientId());

        // 3. On utilise les données combinées
        return "Le patient " + patient.getFirstName() + " " + patient.getLastName() +
                " est hospitalisé pour : " + hosp.getReason();
=======
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.Hospitalization.config.RabbitMQConfig;
import tn.SoftCare.Hospitalization.dto.ClinicalTimelineEventDTO;
import tn.SoftCare.Hospitalization.dto.HospitalizationDTO;
import tn.SoftCare.Hospitalization.dto.HospitalizationStats;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.model.Report;
import tn.SoftCare.Hospitalization.repository.DepartmentRepository;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class HospitalizationService {

    private final HospitalizationRepository hospitalizationRepository;
    private final DepartmentRepository departmentRepository;
    private final RabbitTemplate rabbitTemplate;

    /* =======================================================
       🔍 SEARCH & SORT
    ======================================================= */
    /* =======================================================
   ✏️ UPDATE HOSPITALIZATION
======================================================= */
    @Transactional
    public Hospitalization updateHospitalization(String id, Hospitalization updatedData) {

        Hospitalization existingHosp = hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));

        boolean hasBedChanged =
                !existingHosp.getBedNumber().equals(updatedData.getBedNumber()) ||
                        !existingHosp.getDepartmentId().equals(updatedData.getDepartmentId());

        if (hasBedChanged) {

            // 🔹 Libérer l'ancien lit
            Department oldDept = departmentRepository
                    .findById(existingHosp.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Old department not found"));

            oldDept.getBeds().stream()
                    .filter(b -> b.getBedNumber().equals(existingHosp.getBedNumber()))
                    .findFirst()
                    .ifPresent(bed -> bed.setOccupied(false));

            if (oldDept.getCurrentOccupancy() > 0) {
                oldDept.setCurrentOccupancy(oldDept.getCurrentOccupancy() - 1);
            }
            departmentRepository.save(oldDept);

            // 🔹 Occuper le nouveau lit
            Department newDept = departmentRepository
                    .findById(updatedData.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("New department not found"));

            newDept.getBeds().stream()
                    .filter(b -> b.getBedNumber().equals(updatedData.getBedNumber()))
                    .findFirst()
                    .ifPresent(bed -> {
                        if (bed.isOccupied()) {
                            throw new RuntimeException("New bed is already occupied!");
                        }
                        bed.setOccupied(true);
                    });

            newDept.setCurrentOccupancy(newDept.getCurrentOccupancy() + 1);
            departmentRepository.save(newDept);
        }


        // Mise à jour des champs
        existingHosp.setDepartmentId(updatedData.getDepartmentId());
        existingHosp.setBedNumber(updatedData.getBedNumber());
        existingHosp.setReason(updatedData.getReason());
        existingHosp.setStatus(updatedData.getStatus());

        return hospitalizationRepository.save(existingHosp);
    }
    @Transactional
    public void deleteHospitalization(String id){

        Hospitalization hosp = hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Hospitalization not found with id: " + id));

        // ✔️ Si le patient est encore admis → libérer les ressources
        if ("Admitted".equalsIgnoreCase(hosp.getStatus())
                && hosp.getDepartmentId() != null) {

            Department dept = departmentRepository.findById(hosp.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));

            // 🔹 Libérer le lit
            if (hosp.getBedNumber() != null) {
                dept.getBeds().stream()
                        .filter(bed -> bed.getBedNumber().equals(hosp.getBedNumber()))
                        .findFirst()
                        .ifPresent(bed -> {
                            bed.setOccupied(false);
                            System.out.println("Bed " + bed.getBedNumber() + " is now free.");
                        });
            }

            // 🔹 Décrémenter occupation
            if (dept.getCurrentOccupancy() > 0) {
                dept.setCurrentOccupancy(dept.getCurrentOccupancy() - 1);
            }

            // 🔹 Sauvegarder département (IMPORTANT en JPA)
            departmentRepository.save(dept);
        }

        // ✔️ Supprimer hospitalisation (MySQL / JPA)
        hospitalizationRepository.delete(hosp);
    }

    /* =======================================================
   🔄 TRANSFER PATIENT BED
======================================================= */
    @Transactional
    public Hospitalization transferPatientBed(
            String hospitalizationId,
            String targetDepartmentId,
            String targetBedNumber) {

        Hospitalization hosp = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));

        if (!"ADMITTED".equalsIgnoreCase(hosp.getStatus())) {
            throw new RuntimeException("Patient is not currently admitted.");
        }

        String oldDepartmentId = hosp.getDepartmentId();
        String oldBedNumber = hosp.getBedNumber();

        // ======================
        // 1. LIBÉRER ANCIEN LIT
        // ======================
        Department oldDept = departmentRepository.findById(oldDepartmentId)
                .orElseThrow(() -> new RuntimeException("Old department not found"));

        oldDept.getBeds().stream()
                .filter(b -> oldBedNumber.equals(b.getBedNumber()))
                .findFirst()
                .ifPresent(b -> b.setOccupied(false));

        if (oldDept.getCurrentOccupancy() > 0) {
            oldDept.setCurrentOccupancy(oldDept.getCurrentOccupancy() - 1);
        }

        departmentRepository.save(oldDept);

        // ======================
        // 2. OCCUPER NOUVEAU LIT
        // ======================
        Department newDept = departmentRepository.findById(targetDepartmentId)
                .orElseThrow(() -> new RuntimeException("Target department not found"));

        Department.Bed targetBed = newDept.getBeds().stream()
                .filter(b -> targetBedNumber.equals(b.getBedNumber()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Target bed not found"));

        if (targetBed.isOccupied()) {
            throw new RuntimeException("Target bed is already occupied!");
        }

        targetBed.setOccupied(true);

        if (!oldDepartmentId.equals(targetDepartmentId)) {
            newDept.setCurrentOccupancy(newDept.getCurrentOccupancy() + 1);
        }

        departmentRepository.save(newDept);

        // ======================
        // 3. UPDATE HOSPITALIZATION
        // ======================
        hosp.setDepartmentId(targetDepartmentId);
        hosp.setBedNumber(targetBedNumber);

        // ======================
        // 4. LOG REPORT (IMPORTANT FIX JPA)
        // ======================
        Report report = new Report();
        report.setId(UUID.randomUUID().toString());
        report.setReportDate(LocalDateTime.now());
        report.setDiagnosis("SYSTEM TRANSFER");
        report.setNotes("Transferred from Bed " + oldBedNumber + " to " + targetBedNumber);
        report.setHospitalization(hosp);

        if (hosp.getReports() == null) {
            hosp.setReports(new ArrayList<>());
        }

        hosp.getReports().add(report);

        return hospitalizationRepository.save(hosp);
    }
    public List<Hospitalization> searchAndSortHospitalizations(
            String patientId,
            String departmentId,
            String status,
            String sortBy,
            String sortDir) {

        List<Hospitalization> hospitalizations = hospitalizationRepository.findAll();

        return hospitalizations.stream()
                .filter(h -> patientId == null || patientId.isBlank() ||
                        h.getPatientId().toLowerCase().contains(patientId.toLowerCase()))
                .filter(h -> departmentId == null || departmentId.isBlank() ||
                        h.getDepartmentId().equalsIgnoreCase(departmentId))
                .filter(h -> status == null || status.isBlank() ||
                        h.getStatus().equalsIgnoreCase(status))
                .sorted(getHospitalizationComparator(sortBy, sortDir))
                .collect(Collectors.toList());
    }

    private Comparator<Hospitalization> getHospitalizationComparator(String sortBy, String sortDir) {
        Comparator<Hospitalization> comparator;

        if ("patientId".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Hospitalization::getPatientId,
                    Comparator.nullsLast(String::compareToIgnoreCase));
        } else if ("status".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Hospitalization::getStatus,
                    Comparator.nullsLast(String::compareToIgnoreCase));
        } else {
            comparator = Comparator.comparing(Hospitalization::getAdmissionDate,
                    Comparator.nullsLast(LocalDateTime::compareTo));
        }

        return "asc".equalsIgnoreCase(sortDir) ? comparator : comparator.reversed();
    }

    /* =======================================================
       📅 PROLONGED STAYS
    ======================================================= */
    public List<Hospitalization> getProlongedStays() {
        LocalDateTime limitDate = LocalDateTime.now().minusDays(10);
        return hospitalizationRepository
                .findByAdmissionDateBeforeAndStatusIgnoreCase(limitDate, "Admitted");
    }

    /* =======================================================
       🛏 FIND AVAILABLE BEDS
    ======================================================= */
    public List<Department.Bed> findAvailableBedsInDepartment(String departmentId) {
        List<Hospitalization> activeHosp =
                hospitalizationRepository.findByDepartmentIdAndStatus(departmentId, "Admitted");

        List<String> occupiedBeds = activeHosp.stream()
                .map(Hospitalization::getBedNumber)
                .toList();

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        return department.getBeds().stream()
                .filter(bed -> !bed.isOccupied())
                .filter(bed -> !occupiedBeds.contains(bed.getBedNumber()))
                .collect(Collectors.toList());
    }

    /* =======================================================
       🏥 ADMIT PATIENT
    ======================================================= */
    public Hospitalization admitPatient(Hospitalization hospitalization) {

        hospitalizationRepository
                .findByPatientIdAndStatusIgnoreCase(
                        hospitalization.getPatientId(), "Admitted")
                .ifPresent(h -> {
                    throw new RuntimeException("Patient already admitted!");
                });

        Department dept = departmentRepository.findById(hospitalization.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if ("Inactive".equalsIgnoreCase(dept.getStatus())) {
            throw new RuntimeException("Department is inactive.");
        }

        if (dept.getCurrentOccupancy() >= dept.getTotalCapacity()) {
            throw new RuntimeException("Department is full.");
        }

        Department.Bed bed = dept.getBeds().stream()
                .filter(b -> b.getBedNumber().equals(hospitalization.getBedNumber()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Bed not found"));

        if (bed.isOccupied()) {
            throw new RuntimeException("Bed already occupied.");
        }

        bed.setOccupied(true);
        dept.setCurrentOccupancy(dept.getCurrentOccupancy() + 1);
        departmentRepository.save(dept);

        hospitalization.setAdmissionDate(LocalDateTime.now());
        hospitalization.setStatus("Admitted");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, "ADMISSION:" + hospitalization.getId());
        return hospitalizationRepository.save(hospitalization);
    }

    /* =======================================================
       🚪 DISCHARGE PATIENT
    ======================================================= */
    public Hospitalization dischargePatient(String hospitalizationId) {

        Hospitalization hosp = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));

        if ("Discharged".equalsIgnoreCase(hosp.getStatus())) {
            return hosp;
        }

        Department dept = departmentRepository.findById(hosp.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        dept.getBeds().stream()
                .filter(b -> b.getBedNumber().equals(hosp.getBedNumber()))
                .findFirst()
                .ifPresent(b -> b.setOccupied(false));

        if (dept.getCurrentOccupancy() > 0) {
            dept.setCurrentOccupancy(dept.getCurrentOccupancy() - 1);
        }

        departmentRepository.save(dept);

        hosp.setDischargeDate(LocalDateTime.now());
        hosp.setStatus("Discharged");

        if (hosp.getAdmissionDate() != null) {
            long days = ChronoUnit.DAYS.between(
                    hosp.getAdmissionDate().toLocalDate(),
                    hosp.getDischargeDate().toLocalDate());
            hosp.setTotalStayDays(days <= 0 ? 1 : days);
        }

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                hosp.getId());

        return hospitalizationRepository.save(hosp);
    }

    /* =======================================================
       📄 REPORT MANAGEMENT
    ======================================================= */




    /* =======================================================
       📊 BASIC CRUD
    ======================================================= */
    public List<Hospitalization> getAllHospitalizations() {
        return hospitalizationRepository.findAll();
    }

    public List<Hospitalization> getByPatientId(String patientId) {
        return hospitalizationRepository.findByPatientId(patientId);
    }

    public Optional<Hospitalization> getActiveByPatientId(String patientId) {
        return hospitalizationRepository
                .findByPatientIdAndStatus(patientId, "Admitted");
    }

    public Hospitalization getHospitalizationById(String id) {
        return hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));
    }

    /* =======================================================
       📊 STATISTICS
    ======================================================= */
    public HospitalizationStats getStatistics() {
        List<Hospitalization> all = hospitalizationRepository.findAll();

        long total = all.size();
        long active = all.stream()
                .filter(h -> "Admitted".equalsIgnoreCase(h.getStatus()))
                .count();
        long discharged = all.stream()
                .filter(h -> "Discharged".equalsIgnoreCase(h.getStatus()))
                .count();

        double avgStay = all.stream()
                .filter(h -> h.getTotalStayDays() != null)
                .mapToLong(Hospitalization::getTotalStayDays)
                .average()
                .orElse(0.0);

        Map<String, Long> causesMap = all.stream()
                .filter(h -> h.getReason() != null)
                .collect(Collectors.groupingBy(
                        h -> h.getReason().toLowerCase(),
                        Collectors.counting()));

        List<HospitalizationStats.CauseStat> topCauses = causesMap.entrySet()
                .stream()
                .map(e -> new HospitalizationStats.CauseStat(e.getKey(), e.getValue()))
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .limit(5)
                .toList();

        Map<String, Long> deptMap = all.stream()
                .filter(h -> h.getDepartmentId() != null)
                .collect(Collectors.groupingBy(
                        Hospitalization::getDepartmentId,
                        Collectors.counting()));

        List<HospitalizationStats.DepartmentStat> topDepartments =
                deptMap.entrySet().stream()
                        .map(e -> {
                            String name = departmentRepository.findById(e.getKey())
                                    .map(Department::getName)
                                    .orElse("Unknown");
                            return new HospitalizationStats.DepartmentStat(name, e.getValue());
                        })
                        .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                        .toList();

        return new HospitalizationStats(
                total,
                active,
                discharged,
                Math.round(avgStay * 10.0) / 10.0,
                topCauses,
                topDepartments
        );
    }

    /* =======================================================
       📄 DTO
    ======================================================= */
    public HospitalizationDTO getHospitalizationDTO(String id) {
        Hospitalization hosp = getHospitalizationById(id);

        HospitalizationDTO dto = new HospitalizationDTO();
        dto.setId(hosp.getId());
        dto.setPatientId(hosp.getPatientId());
        dto.setDepartmentId(hosp.getDepartmentId());
        dto.setBedNumber(hosp.getBedNumber());
        dto.setReason(hosp.getReason());
        dto.setStatus(hosp.getStatus());
        dto.setAdmissionDate(hosp.getAdmissionDate());

        departmentRepository.findById(hosp.getDepartmentId())
                .ifPresent(dept -> dto.setDepartmentName(dept.getName()));

        return dto;
    }

    /* =======================================================
       🔄 TIMELINE
    ======================================================= */
    public List<ClinicalTimelineEventDTO> getTimeline(String hospitalizationId) {
        Hospitalization hosp = getHospitalizationById(hospitalizationId);
        List<ClinicalTimelineEventDTO> timeline = new ArrayList<>();

        timeline.add(new ClinicalTimelineEventDTO(
                hosp.getAdmissionDate(),
                "ADMISSION",
                "Patient Admitted",
                "Reason: " + hosp.getReason(),
                null,
                null
        ));




        if (hosp.getDischargeDate() != null) {
            timeline.add(new ClinicalTimelineEventDTO(
                    hosp.getDischargeDate(),
                    "DISCHARGE",
                    "Patient Discharged",
                    "Status: Completed",
                    null,
                    null
            ));
        }

        timeline.sort((e1, e2) -> e2.getTimestamp().compareTo(e1.getTimestamp()));
        return timeline;
>>>>>>> origin/Hospitalization
    }
}