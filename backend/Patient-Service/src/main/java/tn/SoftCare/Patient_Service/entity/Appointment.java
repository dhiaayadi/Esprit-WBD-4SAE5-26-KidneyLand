package tn.SoftCare.Patient_Service.entity;

import lombok.Data;

@Data
public class Appointment {
    private String title;      // ex: "General Health Check up"
    private String doctor;     // ex: "Dr. Dianne Philips"
    private String time;       // ex: "10:00-11:00 AM"
    private String status;     // Classe CSS (ex: "status-green" ou "status-orange")
    private String statusText; // ex: "Active" ou "Pending"
    private String img;        // ex: "assets/img/profiles/avatar-05.jpg"
}