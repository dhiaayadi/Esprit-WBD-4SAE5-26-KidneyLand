package tn.SoftCare.Hospitalization;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import tn.SoftCare.Hospitalization.config.RabbitMQConfig;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.repository.DepartmentRepository;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;
import tn.SoftCare.Hospitalization.service.HospitalizationService;

@ExtendWith(MockitoExtension.class)
class HospitalizationServiceTest {

    // 1. MOCK DES DÉPENDANCES
    @Mock private HospitalizationRepository hospitalizationRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private RabbitTemplate rabbitTemplate;
    @Mock private MongoTemplate mongoTemplate; // Même si on ne l'utilise pas dans ces 3 tests, il faut le mocker pour le @RequiredArgsConstructor

    // 2. INJECTION DANS LE SERVICE
    @InjectMocks
    private HospitalizationService hospitalizationService;

    // Variables de test
    private Department mockDept;
    private Department.Bed bed1;
    private Department.Bed bed2;
    private Hospitalization mockHosp;

    @BeforeEach
    void setUp() {
        // Préparation des Lits
        bed1 = new Department.Bed();
        bed1.setBedNumber("BED-01");
        bed1.setOccupied(false);

        bed2 = new Department.Bed();
        bed2.setBedNumber("BED-02");
        bed2.setOccupied(false);

        List<Department.Bed> beds = new ArrayList<>();
        beds.add(bed1);
        beds.add(bed2);

        // Préparation du Département
        mockDept = new Department();
        mockDept.setId("DEPT-URG");
        mockDept.setName("Urgences");
        mockDept.setStatus("Active");
        mockDept.setTotalCapacity(10);
        mockDept.setCurrentOccupancy(0);
        mockDept.setBeds(beds);

        // Préparation de l'Hospitalisation
        mockHosp = new Hospitalization();
        mockHosp.setId("HOSP-111");
        mockHosp.setPatientId("PAT-999");
        mockHosp.setDepartmentId("DEPT-URG");
        mockHosp.setBedNumber("BED-01");
        mockHosp.setStatus("Admitted"); // Ton code met "Admitted" avec un 'A' majuscule
        mockHosp.setAdmissionDate(LocalDateTime.now().minusDays(5)); // Admis il y a 5 jours
    }

    // =========================================================================
    // TEST 1 : ADMIT PATIENT (Succès)
    // =========================================================================
    @Test
    void shouldAdmitPatient_And_LockBed_And_IncrementOccupancy() {
        // ARRANGE
        // On simule que le patient n'est pas déjà admis
        when(hospitalizationRepository.findByPatientIdAndStatusIgnoreCase("PAT-999", "Admitted")).thenReturn(Optional.empty());
        // On simule la recherche du département
        when(departmentRepository.findById("DEPT-URG")).thenReturn(Optional.of(mockDept));
        // On simule la sauvegarde (retourne l'objet tel quel)
        when(hospitalizationRepository.save(any(Hospitalization.class))).thenAnswer(i -> i.getArguments()[0]);

        // ACT
        Hospitalization result = hospitalizationService.admitPatient(mockHosp);

        // ASSERT
        assertNotNull(result.getAdmissionDate(), "La date d'admission doit être générée");
        assertEquals("Admitted", result.getStatus());

        // Vérifier la logique métier complexe :
        assertTrue(bed1.isOccupied(), "Le lit BED-01 doit être marqué comme occupé");
        assertEquals(1, mockDept.getCurrentOccupancy(), "L'occupation du département doit passer de 0 à 1");

        // Vérifier les appels en base
        verify(departmentRepository, times(1)).save(mockDept);
        verify(hospitalizationRepository, times(1)).save(mockHosp);
    }

    // =========================================================================
    // TEST 2 : ADMIT PATIENT (Échec - Lit déjà pris)
    // =========================================================================
    @Test
    void shouldThrowException_When_AdmittingToOccupiedBed() {
        // ARRANGE
        bed1.setOccupied(true); // ⚠️ On met le lit en "occupé" avant l'admission !

        when(hospitalizationRepository.findByPatientIdAndStatusIgnoreCase("PAT-999", "Admitted")).thenReturn(Optional.empty());
        when(departmentRepository.findById("DEPT-URG")).thenReturn(Optional.of(mockDept));

        // ACT & ASSERT
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            hospitalizationService.admitPatient(mockHosp);
        });

        assertEquals("Bed BED-01 is already taken!", exception.getMessage());

        // Sécurité : On vérifie qu'on n'a JAMAIS sauvegardé le département ni l'hospitalisation
        verify(departmentRepository, never()).save(any());
        verify(hospitalizationRepository, never()).save(any());
    }

    // =========================================================================
    // TEST 3 : DISCHARGE PATIENT
    // =========================================================================
    @Test
    void shouldDischargePatient_And_FreeBed_And_SendRabbitMessage() {
        // ARRANGE
        bed1.setOccupied(true); // Le lit est actuellement pris
        mockDept.setCurrentOccupancy(1); // Le département a 1 patient

        when(hospitalizationRepository.findById("HOSP-111")).thenReturn(Optional.of(mockHosp));
        when(departmentRepository.findById("DEPT-URG")).thenReturn(Optional.of(mockDept));
        when(hospitalizationRepository.save(any(Hospitalization.class))).thenAnswer(i -> i.getArguments()[0]);

        // ACT
        Hospitalization result = hospitalizationService.dischargePatient("HOSP-111");

        // ASSERT
        // Vérifier l'Hospitalisation
        assertEquals("Discharged", result.getStatus());
        assertNotNull(result.getDischargeDate());
        assertEquals(5, result.getTotalStayDays(), "La durée devrait être de 5 jours (AdmissionDate était il y a 5 jours)");

        // Vérifier le Département (Logique critique !)
        assertFalse(bed1.isOccupied(), "Le lit BED-01 DOIT être libéré (false)");
        assertEquals(0, mockDept.getCurrentOccupancy(), "L'occupation doit retomber à 0");

        // Vérifier RabbitMQ
        verify(rabbitTemplate, times(1)).convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, "HOSP-111");
    }

    // =========================================================================
    // TEST 4 : TRANSFER BED
    // =========================================================================
    @Test
    void shouldTransferBed_And_CreateSystemLog() {
        // ARRANGE : Le patient est au BED-01, on le transfère au BED-02
        bed1.setOccupied(true);
        bed2.setOccupied(false);
        mockDept.setCurrentOccupancy(1);

        when(hospitalizationRepository.findById("HOSP-111")).thenReturn(Optional.of(mockHosp));
        when(departmentRepository.findById("DEPT-URG")).thenReturn(Optional.of(mockDept)); // Ancien Dept
        // Pas besoin de moquer le newDept car c'est le même dans ce test, findById renverra le même mockDept

        when(hospitalizationRepository.save(any(Hospitalization.class))).thenAnswer(i -> i.getArguments()[0]);

        // ACT
        // On transfère le patient au même département, mais au lit BED-02
        Hospitalization result = hospitalizationService.transferPatientBed("HOSP-111", "DEPT-URG", "BED-02");

        // ASSERT
        // 1. Vérification des lits
        assertFalse(bed1.isOccupied(), "L'ancien lit BED-01 doit être libéré");
        assertTrue(bed2.isOccupied(), "Le nouveau lit BED-02 doit être occupé");

        // 2. Vérification des données patient
        assertEquals("BED-02", result.getBedNumber(), "Le patient doit avoir le nouveau lit");

        // 3. Vérification du rapport automatique (SYSTEM LOG)
        assertNotNull(result.getReports());
        assertEquals(1, result.getReports().size());
        assertEquals("SYSTEM LOG", result.getReports().get(0).getDiagnosis());
        assertTrue(result.getReports().get(0).getNotes().contains("to Bed BED-02"));
    }
}