package com.relayfreight.shipment;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "legs") @Data @NoArgsConstructor
public class Leg {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long shipmentId;
    private Integer sequenceOrder;
    private String fromCity;
    private String toCity;
    private Double fromLat;
    private Double fromLng;
    private Double toLat;
    private Double toLng;
    private Double distanceKm;
    private Double estimatedHours;
    private String status = "OPEN";
    private LocalDateTime bidWindowStart;
    private LocalDateTime bidWindowEnd;
    private LocalDateTime createdAt = LocalDateTime.now();
}
