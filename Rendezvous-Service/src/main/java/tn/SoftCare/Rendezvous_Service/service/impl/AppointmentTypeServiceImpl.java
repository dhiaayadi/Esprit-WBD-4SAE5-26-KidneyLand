package tn.SoftCare.Rendezvous_Service.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.SoftCare.Rendezvous_Service.entity.AppointmentType;
import tn.SoftCare.Rendezvous_Service.repository.AppointmentTypeRepository;
import tn.SoftCare.Rendezvous_Service.service.AppointmentTypeService;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentTypeServiceImpl implements AppointmentTypeService {

    @Autowired
    private AppointmentTypeRepository repository;

    @Override
    public AppointmentType createType(AppointmentType type) {
        return repository.save(type);
    }

    @Override
    public List<AppointmentType> getAllTypes() {
        return repository.findAll();
    }

    @Override
    public Optional<AppointmentType> getTypeById(Long id) {
        return repository.findById(id);
    }

    @Override
    public AppointmentType updateType(Long id, AppointmentType typeDetails) {
        return repository.findById(id).map(existingType -> {
            // Mise à jour des champs basiques
            existingType.setName(typeDetails.getName());
            existingType.setDescription(typeDetails.getDescription());

            // Mise à jour des champs spécifiques à TON entité
            existingType.setEstimatedDuration(typeDetails.getEstimatedDuration());
            existingType.setRequiresPreparation(typeDetails.getRequiresPreparation());
            existingType.setColorCode(typeDetails.getColorCode());

            return repository.save(existingType);
        }).orElse(null);
    }

    @Override
    public void deleteType(Long id) {
        repository.deleteById(id);
    }
}