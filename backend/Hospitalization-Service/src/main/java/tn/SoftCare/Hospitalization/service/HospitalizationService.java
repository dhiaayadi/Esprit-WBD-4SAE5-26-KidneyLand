package tn.SoftCare.Hospitalization.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.Hospitalization.config.RabbitMQConfig;
import tn.SoftCare.Hospitalization.dto.HospitalizationStats;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.model.Report;
import tn.SoftCare.Hospitalization.repository.DepartmentRepository;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class HospitalizationService {

    @Autowired
    private HospitalizationRepository hospitalizationRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    // Remplacement de MongoTemplate par EntityManager
    @PersistenceContext
    private EntityManager entityManager;

    public List<Hospitalization> searchAndSortHospitalizations(
            String patientId,
            String departmentId,
            String status,
            String sortBy,
            String sortDir) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Hospitalization> query = cb.createQuery(Hospitalization.class);
        Root<Hospitalization> root = query.from(Hospitalization.class);

        List<Predicate> predicates = new ArrayList<>();

        // 1. Filtres dynamiques
        if (patientId != null && !patientId.trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("patientId")), "%" + patientId.toLowerCase() + "%"));
        }
        if (departmentId != null && !departmentId.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("departmentId"), departmentId));
        }
        if (status != null && !status.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("status"), status));
        }

        if (!predicates.isEmpty()) {
            query.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        // 2. Tri dynamique
        String sortProperty = (sortBy != null && !sortBy.trim().isEmpty()) ? sortBy : "admissionDate";
        if ("desc".equalsIgnoreCase(sortDir)) {
            query.orderBy(cb.desc(root.get(sortProperty)));
        } else {
            query.orderBy(cb.asc(root.get(sortProperty)));
        }

        // 3. Exécution
        TypedQuery<Hospitalization> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    public List<Hospitalization> getProlongedStays() {
        LocalDateTime limitDate = LocalDateTime.now().minusDays(10);
        return hospitalizationRepository.findByAdmissionDateBeforeAndStatusIgnoreCase(limitDate, "Admitted");
    }

    public List<Department.Bed> findAvailableBedsInDepartment(String departmentId) {
        List<Hospitalization> activeHosp = hospitalizationRepository.findByStatus("ACTIVE");

        List<String> occupiedBedNumbers = activeHosp.stream()
                .map(Hospitalization::getBedNumber)
                .collect(Collectors.toList());

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Département introuvable !"));

        return department.getBeds().stream()
                .filter(bed -> !bed.isOccupied())
                .filter(bed -> !occupiedBedNumbers.contains(bed.getBedNumber()))
                .collect(Collectors.toList());
    }

    public Hospitalization admitPatient(Hospitalization hospitalization) {
        Optional<Hospitalization> existingActive = hospitalizationRepository
                .findByPatientIdAndStatusIgnoreCase(hospitalization.getPatientId(), "Admitted");

        if (existingActive.isPresent()) {
            throw new RuntimeException("Patient " + hospitalization.getPatientId() + " is already admitted to a bed! Discharge them first.");
        }

        Department dept = departmentRepository.findById(hospitalization.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if ("Inactive".equals(dept.getStatus())) {
            throw new RuntimeException("Cannot admit patient: Department is Inactive.");
        }
        if (dept.getCurrentOccupancy() >= dept.getTotalCapacity()) {
            throw new RuntimeException("Cannot admit patient: Department is Full!");
        }

        dept.setCurrentOccupancy(dept.getCurrentOccupancy() + 1);
        departmentRepository.save(dept);

        hospitalization.setAdmissionDate(LocalDateTime.now());
        hospitalization.setStatus("Admitted");
        return hospitalizationRepository.save(hospitalization);
    }

    public Hospitalization dischargePatient(String hospitalizationId) {
        Hospitalization hosp = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found with ID: " + hospitalizationId));

        if ("Discharged".equalsIgnoreCase(hosp.getStatus())) {
            return hosp;
        }

        if (hosp.getDepartmentId() != null) {
            departmentRepository.findById(hosp.getDepartmentId()).ifPresent(dept -> {
                if (dept.getCurrentOccupancy() > 0) {
                    dept.setCurrentOccupancy(dept.getCurrentOccupancy() - 1);
                    departmentRepository.save(dept);
                }
            });
        }

        hosp.setDischargeDate(LocalDateTime.now());
        hosp.setStatus("Discharged");

        // On calcule et on assigne à la propriété @Transient
        if (hosp.getAdmissionDate() != null) {
            long days = ChronoUnit.DAYS.between(
                    hosp.getAdmissionDate().toLocalDate(),
                    hosp.getDischargeDate().toLocalDate()
            );
            hosp.setTotalStayDays(days == 0 ? 1 : days);
        }

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, hospitalizationId);
            System.out.println("Message envoyé à RabbitMQ : Sortie du patient/hospitalisation ID " + hospitalizationId);
        }

        return hospitalizationRepository.save(hosp);
    }

    // 🌟 ADAPTÉ POUR JPA : Lien bidirectionnel avec l'entité Report
    public Hospitalization addReport(String id, Report report) {
        Hospitalization h = hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));

        if (h.getReports() == null) {
            h.setReports(new ArrayList<>());
        }

        if (report.getReportDate() == null) report.setReportDate(LocalDateTime.now());

        // On lie le rapport à l'hospitalisation (Clé étrangère JPA)
        report.setHospitalization(h);

        h.getReports().add(report);
        return hospitalizationRepository.save(h);
    }

    public Hospitalization updateReport(String hospitalizationId, String reportId, Report updatedReport) {
        Hospitalization hosp = getHospitalizationById(hospitalizationId);

        if (hosp.getReports() != null) {
            for (Report r : hosp.getReports()) {
                if (r.getId().equals(reportId)) {
                    r.setDiagnosis(updatedReport.getDiagnosis());
                    r.setTreatmentsPerformed(updatedReport.getTreatmentsPerformed());
                    r.setProcedures(updatedReport.getProcedures());
                    r.setNotes(updatedReport.getNotes());
                    break;
                }
            }
        }
        return hospitalizationRepository.save(hosp);
    }

    public List<Hospitalization> getAllHospitalizations() {
        return hospitalizationRepository.findAll();
    }

    public List<Hospitalization> getByPatientId(String patientId) {
        return hospitalizationRepository.findByPatientId(patientId);
    }

    public Optional<Hospitalization> getActiveByPatientId(String patientId) {
        return hospitalizationRepository.findByPatientIdAndStatus(patientId, "ADMITTED");
    }

    public List<String> getOccupiedBeds(String departmentId) {
        List<Hospitalization> active = hospitalizationRepository.findByDepartmentIdAndStatus(departmentId, "Admitted");
        return active.stream()
                .map(Hospitalization::getBedNumber)
                .toList();
    }

    public void deleteHospitalization(String id) {
        Hospitalization hosp = hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found with id: " + id));

        if ("Admitted".equalsIgnoreCase(hosp.getStatus())) {
            if (hosp.getDepartmentId() != null) {
                departmentRepository.findById(hosp.getDepartmentId()).ifPresent(dept -> {
                    if (dept.getCurrentOccupancy() > 0) {
                        dept.setCurrentOccupancy(dept.getCurrentOccupancy() - 1);
                        departmentRepository.save(dept);
                    }
                });
            }
        }

        hospitalizationRepository.delete(hosp);
    }

    public Hospitalization getHospitalizationById(String id) {
        return hospitalizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospitalization not found"));
    }

    public Hospitalization updateHospitalization(String id, Hospitalization updatedData) {
        Hospitalization existing = getHospitalizationById(id);
        existing.setPatientId(updatedData.getPatientId());
        existing.setReason(updatedData.getReason());
        return hospitalizationRepository.save(existing);
    }

    public HospitalizationStats getStatistics() {
        List<Hospitalization> all = hospitalizationRepository.findAll();

        long total = all.size();
        long active = all.stream().filter(h -> "ADMITTED".equalsIgnoreCase(h.getStatus())).count();
        long discharged = all.stream().filter(h -> "DISCHARGED".equalsIgnoreCase(h.getStatus())).count();

        // Recalcul en direct des jours de séjour car le champ est @Transient en BDD
        double avgStay = all.stream()
                .filter(h -> h.getAdmissionDate() != null && h.getDischargeDate() != null)
                .mapToLong(h -> {
                    long days = ChronoUnit.DAYS.between(h.getAdmissionDate().toLocalDate(), h.getDischargeDate().toLocalDate());
                    return days == 0 ? 1 : days;
                })
                .average()
                .orElse(0.0);

        Map<String, Long> causesMap = all.stream()
                .filter(h -> h.getReason() != null && !h.getReason().trim().isEmpty())
                .collect(Collectors.groupingBy(
                        h -> h.getReason().trim().toLowerCase(),
                        Collectors.counting()
                ));

        List<HospitalizationStats.CauseStat> topCauses = causesMap.entrySet().stream()
                .map(e -> new HospitalizationStats.CauseStat(e.getKey(), e.getValue()))
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .limit(5)
                .collect(Collectors.toList());

        double roundedAvg = Math.round(avgStay * 10.0) / 10.0;

        Map<String, Long> deptIdMap = all.stream()
                .filter(h -> h.getDepartmentId() != null && !h.getDepartmentId().isEmpty())
                .collect(Collectors.groupingBy(
                        Hospitalization::getDepartmentId,
                        Collectors.counting()
                ));

        List<HospitalizationStats.DepartmentStat> topDepartments = deptIdMap.entrySet().stream()
                .map(e -> {
                    String departmentId = e.getKey();
                    long count = e.getValue();
                    String departmentName = "Unknown";

                    try {
                        Department dept = departmentRepository.findById(departmentId).orElse(null);
                        if (dept != null) { departmentName = dept.getName(); }
                    } catch (Exception ex) {
                        System.err.println("Erreur récupération nom département");
                    }

                    return new HospitalizationStats.DepartmentStat(departmentName, count);
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());

        return new HospitalizationStats(total, active, discharged, roundedAvg, topCauses, topDepartments);
    }
}