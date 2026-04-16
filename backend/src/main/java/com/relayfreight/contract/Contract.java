package com.relayfreight.contract;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "contracts") @Data @NoArgsConstructor
public class Contract {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long bidId;
    private Long legId;
    @Column(unique = true) private String contractNumber;
    private String shipperName;
    private String shipperPhone;
    private String driverName;
    private String driverPhone;
    private String truckNumber;
    private Double driverRating;
    private String fromCity;
    private String toCity;
    private Double fromLat;
    private Double fromLng;
    private Double toLat;
    private Double toLng;
    private Double distanceKm;
    private Double estimatedHours;
    private String cargoType;
    private Double weight;
    private Double freightAmount;
    private LocalDateTime departureTime;
    private String status = "ACTIVE";
    @Column(columnDefinition = "TEXT") private String clauses;
    private LocalDateTime generatedAt = LocalDateTime.now();
}
