package com.relayfreight.auth;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "drivers") @Data @NoArgsConstructor
public class Driver {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private String city;
    private Double rating = 5.0;
    private Integer totalTrips = 0;
    private String truckNumber;
    private String truckType;
    private String phone;
    private Boolean isAvailable = true;
    private LocalDateTime createdAt = LocalDateTime.now();
}
