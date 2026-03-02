package tn.SoftCare.Rendezvous_Service.dto;

import lombok.Data;

@Data
public class StockMovementDTO {
    private Long itemId;        // Correspond à l'item_id de ton diagramme
    private Integer quantity;   // Correspond à required_quantity
    private String transactionType; // "OUT" pour une consommation
    private String reason;      // Ex: "Consommation RDV #123"
}