package tn.SoftCare.Clinical.Monitoring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import tn.SoftCare.Clinical.Monitoring.service.VitalsSimulatorService;

@Controller
public class MonitoringController {

    @Autowired
    private VitalsSimulatorService simulatorService;

    // Angular enverra un message à "/app/start-monitoring" avec l'ID du patient
    @MessageMapping("/start-monitoring")
    public void startMonitoring(String hospitalizationId) {
        System.out.println("🩺 Demande de monitoring reçue pour l'hospitalisation : " + hospitalizationId);
        simulatorService.addPatientToMonitor(hospitalizationId);
    }
}
