package com.relayfreight.shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    List<Shipment> findByShipperIdOrderByPostedAtDesc(Long shipperId);
}
