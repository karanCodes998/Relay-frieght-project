package com.relayfreight.auth;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity @Table(name = "notification_preferences") @Data @NoArgsConstructor
public class NotificationPreference {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private Long userId;
    private Boolean newBidViaPush = true;
    private Boolean bidAcceptedViaPush = true;
    private Boolean legExpiredViaPush = true;
    private Boolean newLegViaPush = true;
}
