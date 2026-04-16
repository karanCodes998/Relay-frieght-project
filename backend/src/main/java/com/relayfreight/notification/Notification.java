package com.relayfreight.notification;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "notifications") @Data @NoArgsConstructor
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private String title;
    @Column(columnDefinition = "TEXT") private String message;
    private String type;
    private Long referenceId;
    private String referenceType;
    private Boolean isRead = false;
    private LocalDateTime readAt;
    private LocalDateTime createdAt = LocalDateTime.now();
}
