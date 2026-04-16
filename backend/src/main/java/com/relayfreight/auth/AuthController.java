package com.relayfreight.auth;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        try { return ResponseEntity.ok(authService.register(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        try { return ResponseEntity.ok(authService.login(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        User user = authService.me(userId);
        Driver driver = authService.getDriverByUserId(userId);
        if (driver != null) return ResponseEntity.ok(Map.of("user", user, "driver", driver));
        return ResponseEntity.ok(Map.of("user", user));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(HttpServletRequest req, @RequestBody Map<String, String> body) {
        Long userId = (Long) req.getAttribute("userId");
        try { return ResponseEntity.ok(authService.updateProfile(userId, body)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(HttpServletRequest req, @RequestBody Map<String, String> body) {
        Long userId = (Long) req.getAttribute("userId");
        try { authService.changePassword(userId, body); return ResponseEntity.ok(Map.of("message", "Password changed")); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
