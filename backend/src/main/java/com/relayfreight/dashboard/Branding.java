package com.relayfreight.dashboard;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "branding") @Data @NoArgsConstructor
public class Branding {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor = "#1a73e8";
    private String secondaryColor = "#fbbc04";
    private String companyName = "Relay Freight";
    private LocalDateTime updatedAt = LocalDateTime.now();
}
