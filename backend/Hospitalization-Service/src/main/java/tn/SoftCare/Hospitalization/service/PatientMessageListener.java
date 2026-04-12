package tn.SoftCare.Hospitalization.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PatientMessageListener {

    // L'annotation @RabbitListener connecte cette méthode directement à la file d'attente
    @RabbitListener(queues = "patient_queue")
    public void consumeMessageFromQueue(String message) {
        System.out.println("\n======================================================");
        System.out.println("📩 MESSAGE REÇU DANS HOSPITALIZATION-SERVICE !");
        System.out.println("Contenu du message : " + message);
        System.out.println("======================================================\n");

        // C'est ici que tu pourras plus tard écrire le code pour créer un
        // dossier d'hospitalisation automatiquement !
    }
}