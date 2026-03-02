package tn.SoftCare.Patient_Service.repository;
import org.springframework.data.mongodb.repository.MongoRepository;
import tn.SoftCare.Patient_Service.entity.DossierHistory;
import java.util.List;

public interface HistoryRepository extends MongoRepository<DossierHistory, String> {
    List<DossierHistory> findByDossierId(String dossierId);
}