package com.relayfreight.dashboard;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "dashboards") @Data @NoArgsConstructor
public class Dashboard {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private String name;
    private Boolean isDefault = false;
    private LocalDateTime createdAt = LocalDateTime.now();
}
