package com.relayfreight.shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LegRepository extends JpaRepository<Leg, Long> {
    List<Leg> findByShipmentIdOrderBySequenceOrder(Long shipmentId);
    List<Leg> findByStatus(String status);
}
