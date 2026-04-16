package com.relayfreight.notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class NotificationService {
    @Autowired NotificationRepository notifRepo;
    @Autowired SimpMessagingTemplate ws;

    public void create(Long userId, String title, String message, String type, Long refId, String refType) {
        Notification n = new Notification();
        n.setUserId(userId); n.setTitle(title); n.setMessage(message);
        n.setType(type); n.setReferenceId(refId); n.setReferenceType(refType);
        notifRepo.save(n);
        long count = notifRepo.countByUserIdAndIsReadFalse(userId);
        try { ws.convertAndSend("/topic/users/" + userId + "/notifications", Map.of("unreadCount", count)); } catch (Exception ignored) {}
    }

    public void markRead(Long notifId, Long userId) {
        Notification n = notifRepo.findById(notifId).orElseThrow();
        if (!n.getUserId().equals(userId)) throw new RuntimeException("Not authorized");
        n.setIsRead(true); n.setReadAt(LocalDateTime.now()); notifRepo.save(n);
    }

    public void markAllRead(Long userId) {
        notifRepo.findByUserId(userId).forEach(n -> { n.setIsRead(true); n.setReadAt(LocalDateTime.now()); notifRepo.save(n); });
    }
}
