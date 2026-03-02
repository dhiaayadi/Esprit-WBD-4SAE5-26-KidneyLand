package tn.SoftCare.Patient_Service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Patient_Service.entity.DossierMedical;

import java.util.List;
import java.util.Optional;

@Repository
public interface DossierRepository extends MongoRepository<DossierMedical, String> {

    // --- RECHERCHE PAR KEYWORDS (Génération automatique) ---

    // 1. Trouver un patient par son CIN (Unique)
    Optional<DossierMedical> findByCin(String cin);

    // 2. Trouver tous les patients par Nom (Ignorer la casse)
    List<DossierMedical> findByNomIgnoreCase(String nom);

    // 3. Trouver par Groupe Sanguin
    List<DossierMedical> findByGroupeSanguin(String groupeSanguin);

    // --- RECHERCHE PAR @QUERY (L'équivalent du JPQL pour Mongo) ---

    // 4. Recherche complexe : Trouver par nom OU prénom (Like %...%)
    @Query("{ '$or': [ { 'nom': { '$regex': ?0, '$options': 'i' } }, { 'prenom': { '$regex': ?0, '$options': 'i' } } ] }")
    List<DossierMedical> rechercherParNomOuPrenom(String keyword);

    // 5. Trouver les patients critiques (StatutActuel = "Critique")
    @Query("{ 'statutActuel': 'Critique' }")
    List<DossierMedical> trouverPatientsUrgent();
}