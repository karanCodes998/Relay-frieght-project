package com.relayfreight.notification;
import com.relayfreight.auth.NotificationPreference;
import com.relayfreight.auth.NotificationPreferenceRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired NotificationRepository notifRepo;
    @Autowired NotificationService notifService;
    @Autowired NotificationPreferenceRepository prefRepo;

    @GetMapping
    public ResponseEntity<?> all(HttpServletRequest req) {
        return ResponseEntity.ok(notifRepo.findByUserIdOrderByCreatedAtDesc((Long) req.getAttribute("userId")));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<?> unreadCount(HttpServletRequest req) {
        return ResponseEntity.ok(Map.of("count", notifRepo.countByUserIdAndIsReadFalse((Long) req.getAttribute("userId"))));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id, HttpServletRequest req) {
        notifService.markRead(id, (Long) req.getAttribute("userId"));
        return ResponseEntity.ok(Map.of("message", "Marked as read"));
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllRead(HttpServletRequest req) {
        notifService.markAllRead((Long) req.getAttribute("userId"));
        return ResponseEntity.ok(Map.of("message", "All marked as read"));
    }

    @GetMapping("/preferences")
    public ResponseEntity<?> getPrefs(HttpServletRequest req) {
        return ResponseEntity.ok(prefRepo.findByUserId((Long) req.getAttribute("userId")));
    }

    @PutMapping("/preferences")
    public ResponseEntity<?> updatePrefs(HttpServletRequest req, @RequestBody NotificationPreference body) {
        Long userId = (Long) req.getAttribute("userId");
        var pref = prefRepo.findByUserId(userId).orElse(new NotificationPreference());
        pref.setUserId(userId);
        pref.setNewBidViaPush(body.getNewBidViaPush());
        pref.setBidAcceptedViaPush(body.getBidAcceptedViaPush());
        pref.setLegExpiredViaPush(body.getLegExpiredViaPush());
        pref.setNewLegViaPush(body.getNewLegViaPush());
        return ResponseEntity.ok(prefRepo.save(pref));
    }
}
