package tn.SoftCare.Rendezvous_Service.service;

import tn.SoftCare.Rendezvous_Service.entity.AppointmentType;
import java.util.List;
import java.util.Optional;

public interface AppointmentTypeService {
    AppointmentType createType(AppointmentType type);
    List<AppointmentType> getAllTypes();
    Optional<AppointmentType> getTypeById(Long id);
    AppointmentType updateType(Long id, AppointmentType typeDetails);
    void deleteType(Long id);
}