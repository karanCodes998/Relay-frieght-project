package com.relayfreight.dashboard;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "admin_settings") @Data @NoArgsConstructor
public class AdminSetting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String settingKey;
    @Column(columnDefinition = "TEXT") private String settingValue;
    private String settingGroup;
    private LocalDateTime updatedAt = LocalDateTime.now();
}
