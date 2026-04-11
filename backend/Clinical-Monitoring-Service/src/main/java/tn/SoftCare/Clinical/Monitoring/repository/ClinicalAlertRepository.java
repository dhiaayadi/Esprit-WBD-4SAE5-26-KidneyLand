package tn.SoftCare.Clinical.Monitoring.repository;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import tn.SoftCare.Clinical.Monitoring.dto.PatientAlertCount;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalAlert;
import org.springframework.data.mongodb.repository.MongoRepository;
import tn.SoftCare.Clinical.Monitoring.model.VitalSign;

import java.time.LocalDateTime;
import java.util.List;

public interface ClinicalAlertRepository extends MongoRepository<ClinicalAlert, String> {
    List<ClinicalAlert> findByIsAcknowledgedFalse();
    // 🌟 1. ACQUITTEMENT DE MASSE (Bulk Update)
    // On cherche toutes les alertes non acquittées d'un patient
    @Query("{ 'hospitalizationId' : ?0, 'isAcknowledged' : false }")
    // Et on les met toutes à jour en une seule opération de base de données !
    @Update("{ '$set' : { 'isAcknowledged' : true } }")
    long acknowledgeAllActiveAlertsForPatient(String hospitalizationId);
    // 🌟 3. DÉTECTION DE DÉTÉRIORATION (Aggregation Pipeline)
    // 🌟 3. DÉTECTION DE DÉTÉRIORATION (Aggregation Pipeline)
    @Aggregation(pipeline = {
            // 1. Match
            "{ '$match': { 'alertLevel': { $in: ['WARNING', 'CRITICAL'] }, 'isAcknowledged': false, 'triggeredAt': { $gte: ?0 } } }",
            // 2. Group (Le résultat sera sous la clé _id)
            "{ '$group': { '_id': '$hospitalizationId', 'totalAlerts': { $sum: 1 } } }",
            // 3. Match final sur le nombre d'alertes
            "{ '$match': { 'totalAlerts': { $gte: ?1 } } }"
    })
    List<PatientAlertCount> findRapidlyDeterioratingPatients(LocalDateTime since, int minAlerts);
    // 🌟 NOUVEAU : Pour nettoyer TOUTES les alertes de TOUS les patients (Global Clear)
    @Query("{ 'isAcknowledged' : false }")
    @Update("{ '$set' : { 'isAcknowledged' : true } }")
    void acknowledgeAllGlobal();


}