package com.relayfreight.bid;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "bids") @Data @NoArgsConstructor
public class Bid {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long shipmentId;
    private Long legId;
    private Long driverId;
    private Double amount;
    private String status = "PENDING";
    private String note;
    private LocalDateTime createdAt = LocalDateTime.now();
}
