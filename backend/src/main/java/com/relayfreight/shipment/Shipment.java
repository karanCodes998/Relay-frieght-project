package com.relayfreight.shipment;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "shipments") @Data @NoArgsConstructor
public class Shipment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long shipperId;
    private String origin;
    private String destination;
    private String cargoType;
    private Double weight;
    private LocalDateTime departureTime;
    private String status = "DRAFT";
    private Double totalDistanceKm;
    private Double estimatedHours;
    private LocalDateTime postedAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
