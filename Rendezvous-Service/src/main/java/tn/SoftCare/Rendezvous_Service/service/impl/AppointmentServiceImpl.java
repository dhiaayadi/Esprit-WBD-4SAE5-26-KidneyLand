package tn.SoftCare.Rendezvous_Service.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.SoftCare.Rendezvous_Service.client.StockServiceClient;
import tn.SoftCare.Rendezvous_Service.dto.StockMovementDTO;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.entity.AppointmentStatus; // Vérifie bien l'import de ton Enum
import tn.SoftCare.Rendezvous_Service.entity.CareRequirement;
import tn.SoftCare.Rendezvous_Service.repository.AppointmentRepository;
import tn.SoftCare.Rendezvous_Service.repository.CareRequirementRepository;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CareRequirementRepository careRequirementRepository;

    @Autowired
    private StockServiceClient stockServiceClient;

    @Override
    public Appointment createAppointment(Appointment appointment) {
        if (appointment.getStatus() == null) {
            // "PENDING" n'existant pas dans ton Enum, on utilise SCHEDULED par défaut
            appointment.setStatus(AppointmentStatus.SCHEDULED);
        }
        return repository.save(appointment);
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    @Override
    public Optional<Appointment> getAppointmentById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public Appointment updateAppointment(Long id, Appointment appointmentDetails) {
        return repository.findById(id).map(existingAppointment -> {

            // --- 1. MISE À JOUR DU TYPE DE SOIN (Avant la déduction) ---
            // On le fait en premier pour que triggerStockDeduction() puisse lire le nouvel ID
            if (appointmentDetails.getAppointmentType() != null && appointmentDetails.getAppointmentType().getId() != null) {
                existingAppointment.setAppointmentType(appointmentDetails.getAppointmentType());
            }

            // --- 2. LOGIQUE DE DÉDUCTION DE STOCK ---
            // On vérifie si le statut passe de n'importe quoi (sauf COMPLETED) vers COMPLETED
            if (appointmentDetails.getStatus() != null &&
                    appointmentDetails.getStatus() == AppointmentStatus.COMPLETED &&
                    existingAppointment.getStatus() != AppointmentStatus.COMPLETED) {

                System.out.println(">>> [LOG] Passage à COMPLETED détecté pour le RDV #" + id);
                triggerStockDeduction(existingAppointment);
            }

            // --- 3. MISE À JOUR DES AUTRES CHAMPS (PATCH) ---
            if (appointmentDetails.getStatus() != null) {
                existingAppointment.setStatus(appointmentDetails.getStatus());
            }
            if (appointmentDetails.getPatientName() != null) {
                existingAppointment.setPatientName(appointmentDetails.getPatientName());
            }
            if (appointmentDetails.getAppointmentDateTime() != null) {
                existingAppointment.setAppointmentDateTime(appointmentDetails.getAppointmentDateTime());
            }
            if (appointmentDetails.getCin() != null) {
                existingAppointment.setCin(appointmentDetails.getCin());
            }
            if (appointmentDetails.getPhoneNumber() != null) {
                existingAppointment.setPhoneNumber(appointmentDetails.getPhoneNumber());
            }
            if (appointmentDetails.getBirthDate() != null) {
                existingAppointment.setBirthDate(appointmentDetails.getBirthDate());
            }
            if (appointmentDetails.getGender() != null) {
                existingAppointment.setGender(appointmentDetails.getGender());
            }

            return repository.save(existingAppointment);
        }).orElse(null);
    }

    // --- 🛠 MÉTHODE PRIVÉE POUR COMMUNIQUER AVEC LE STOCK-SERVICE ---
    private void triggerStockDeduction(Appointment appointment) {
        if (appointment.getAppointmentType() == null || appointment.getAppointmentType().getId() == null) {
            System.err.println(">>> [ERREUR] Impossible de déduire le stock : Aucun Type de Soin lié au RDV #" + appointment.getId());
            return;
        }

        Long typeId = appointment.getAppointmentType().getId();

        // On cherche la liste des produits nécessaires pour ce type de soin
        List<CareRequirement> requirements = careRequirementRepository.findByAppointmentType_Id(typeId);
        System.out.println(">>> [DEBUG CRITIQUE] Résultat de la recherche : " + requirements.size() + " éléments trouvés.");
        if (requirements.isEmpty()) {
            System.out.println(">>> [INFO] Aucune consommation de stock paramétrée pour le Type de Soin ID: " + typeId);
            return;
        }

        System.out.println(">>> [STOCK] " + requirements.size() + " ingrédients identifiés pour déduction.");

        for (CareRequirement req : requirements) {
            StockMovementDTO movement = new StockMovementDTO();
            movement.setItemId(req.getInventoryItemId());
            movement.setQuantity(req.getRequiredQuantity());
            movement.setTransactionType("OUT");
            movement.setReason("Consommation Soin - RDV #" + appointment.getId());

            try {
                // Appel Feign vers le microservice Stock
                stockServiceClient.processStockMovement(movement);
                System.out.println("✅ [STOCK] Ordre envoyé avec succès pour l'Item ID: " + req.getInventoryItemId());
            } catch (Exception e) {
                System.err.println("❌ [ERREUR STOCK-SERVICE] Échec de l'appel pour l'Item ID " + req.getInventoryItemId() + " : " + e.getMessage());
            }
        }
    }

    @Override
    public void deleteAppointment(Long id) {
        repository.deleteById(id);
    }
    @Override
    public Page<Appointment> getAppointmentsPaged(String search, Pageable pageable) {
        if (search == null || search.isEmpty()) {
            return repository.findAll(pageable);
        }
        return repository.findByPatientNameContainingIgnoreCaseOrCinContainingIgnoreCase(search, search, pageable);

}