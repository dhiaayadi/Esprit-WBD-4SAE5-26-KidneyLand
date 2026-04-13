package tn.softcare.treatmentmanagementservice.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.softcare.treatmentmanagementservice.Entity.Treatment;
import tn.softcare.treatmentmanagementservice.Repository.TreatmentRepository;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TreatmentService {

    @Autowired
    private TreatmentRepository repository;

    public Treatment createTreatment(Treatment treatment) {
        validateDates(treatment.getStartDate(), treatment.getEndDate());

        List<Treatment> activeTreatments = repository.findByPatientIdAndStatus(treatment.getPatientId(), "ACTIVE");
        if (activeTreatments != null) {
            for (Treatment existing : activeTreatments) {
                if (existing.getMedicationName() != null &&
                        existing.getMedicationName().equalsIgnoreCase(treatment.getMedicationName())) {
                    throw new IllegalStateException("Conflict: Patient already has an ACTIVE prescription for " + treatment.getMedicationName());
                }
            }
        }

        treatment.setAccessUrlToken(UUID.randomUUID().toString());
        treatment.setStatus("ACTIVE");
        return repository.save(treatment);
    }

    public List<Treatment> getAllTreatments() {
        return repository.findAll();
    }

    public List<Treatment> getPatientTreatments(String patientId) {
        return repository.findByPatientId(patientId);
    }

    public Treatment getByToken(String token) {
        return repository.findByAccessUrlToken(token).orElse(null);
    }

    // FIX: Changed String id to Long id
    public Treatment updateTreatment(Long id, Treatment updated) {
        validateDates(updated.getStartDate(), updated.getEndDate());

        return repository.findById(id)
                .map(existing -> {
                    if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
                    if (updated.getEndDate() != null) existing.setEndDate(updated.getEndDate());
                    if (updated.getStartDate() != null) existing.setStartDate(updated.getStartDate());
                    if (updated.getMedicationName() != null) existing.setMedicationName(updated.getMedicationName());
                    if (updated.getDosage() != null) existing.setDosage(updated.getDosage());
                    if (updated.getFrequency() != null) existing.setFrequency(updated.getFrequency());
                    if (updated.getPatientId() != null) existing.setPatientId(updated.getPatientId());
                    if (updated.getDoctorId() != null) existing.setDoctorId(updated.getDoctorId());
                    if (updated.getDosesPerDay() != null) existing.setDosesPerDay(updated.getDosesPerDay());
                    if (updated.getNextRefillDate() != null) existing.setNextRefillDate(updated.getNextRefillDate());

                    return repository.save(existing);
                })
                .orElse(null);
    }

    // FIX: Changed String id to Long id
    public void deleteTreatment(Long id) {
        repository.deleteById(id);
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start != null && end != null) {
            if (end.isBefore(start)) {
                throw new IllegalArgumentException("Error: End Date cannot be before Start Date.");
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void autoUpdateExpiredTreatments() {
        System.out.println("Running scheduled task: Checking for expired treatments...");
        LocalDate today = LocalDate.now();
        List<Treatment> activeTreatments = repository.findByStatus("ACTIVE");

        for (Treatment t : activeTreatments) {
            if (t.getEndDate() != null && today.isAfter(t.getEndDate())) {
                t.setStatus("COMPLETED");
                repository.save(t);
                System.out.println("Auto-completed treatment ID: " + t.getId());
            }
        }
    }

    public byte[] generateAllTreatmentsPdf() {
        List<Treatment> treatments = repository.findAll();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);

            document.open();
            document.add(new Paragraph("SOFTCARE - FULL TREATMENT LIST"));
            document.add(new Paragraph("Date: " + LocalDate.now()));
            document.add(new Paragraph("--------------------------------------------------\n"));

            for (Treatment t : treatments) {
                document.add(new Paragraph("Patient: " + t.getPatientId() + " | Med: " + t.getMedicationName() + " | Status: " + t.getStatus()));
                document.add(new Paragraph("Dosage: " + t.getDosage() + " | Starts: " + t.getStartDate() + " | Ends: " + t.getEndDate()));
                document.add(new Paragraph("---"));
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
}