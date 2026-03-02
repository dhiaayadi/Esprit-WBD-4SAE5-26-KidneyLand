package tn.SoftCare.Patient_Service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.SoftCare.Patient_Service.entity.DossierMedical;
import tn.SoftCare.Patient_Service.repository.DossierRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    @Mock
    private DossierRepository patientRepository; // On "simule" la base de données

    @InjectMocks
    private PatientService patientService; // Le vrai service à tester

    @Test
    public void testCreerDossier() {
        // 1. Préparation des données (Arrange)
        DossierMedical dossier = new DossierMedical();
        dossier.setNom("Ayadi");
        dossier.setPrenom("Dhia");

        // On dit au "faux" repository : si on te demande de sauvegarder, renvoie le même dossier avec un ID
        Mockito.when(patientRepository.save(Mockito.any(DossierMedical.class))).thenAnswer(i -> {
            DossierMedical d = i.getArgument(0);
            d.setId("12345");
            return d;
        });

        // 2. Exécution (Act)
        DossierMedical result = patientService.creerDossier(dossier);

        // 3. Vérification (Assert)
        assertNotNull(result.getId());
        assertEquals("Ayadi", result.getNom());
        Mockito.verify(patientRepository, Mockito.times(1)).save(dossier);
    }
}