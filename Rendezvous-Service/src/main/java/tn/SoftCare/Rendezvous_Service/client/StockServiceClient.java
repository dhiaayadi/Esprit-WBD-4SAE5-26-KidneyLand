package tn.SoftCare.Rendezvous_Service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.SoftCare.Rendezvous_Service.dto.StockMovementDTO;

// name = Nom du microservice cible (Stock-Service)
// url = Adresse locale pour le développement
@FeignClient(name = "stock-service", url = "http://localhost:8089")
public interface StockServiceClient {

    @PostMapping("/api/inventory/movement")
    void processStockMovement(@RequestBody StockMovementDTO movementDTO);
}