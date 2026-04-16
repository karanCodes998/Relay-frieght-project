package com.relayfreight.dashboard;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity @Table(name = "widgets") @Data @NoArgsConstructor
public class Widget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long dashboardId;
    private String widgetType;
    private String title;
    @Column(columnDefinition = "TEXT") private String config;
    private Integer positionX = 0;
    private Integer positionY = 0;
    private Integer width = 1;
    private Integer height = 1;
    private LocalDateTime createdAt = LocalDateTime.now();
}
