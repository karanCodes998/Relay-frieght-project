package com.relayfreight.dashboard;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboards")
class DashboardController {

    @Autowired DashboardService dashService;

    @GetMapping
    public ResponseEntity<?> list(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return ResponseEntity.ok(dashService.list(userId));
    }

    @PostMapping
    public ResponseEntity<?> create(HttpServletRequest req, @RequestBody Map<String, String> body) {
        Long userId = (Long) req.getAttribute("userId");
        try {
            return ResponseEntity.ok(dashService.create(userId, body.get("name")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        dashService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Dashboard deleted"));
    }

    @GetMapping("/{id}/widgets")
    public ResponseEntity<?> widgets(@PathVariable Long id, HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return ResponseEntity.ok(dashService.getWidgetsWithData(id, userId));
    }

    @PostMapping("/{id}/widgets")
    public ResponseEntity<?> addWidget(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(dashService.addWidget(id, body));
    }
}

@RestController
@RequestMapping("/api/widgets")
class WidgetController {

    @Autowired DashboardService dashService;

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        dashService.deleteWidget(id);
        return ResponseEntity.ok(Map.of("message", "Widget removed"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(dashService.updateWidget(id, body));
    }
}

@RestController
@RequestMapping("/api/admin")
class AdminController {

    @Autowired AdminService adminService;

    @GetMapping("/settings")
    public ResponseEntity<?> getSettings() {
        return ResponseEntity.ok(adminService.getAllSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<?> updateSettings(@RequestBody Map<String, String> body) {
        adminService.updateSettings(body);
        return ResponseEntity.ok(Map.of("message", "Settings updated"));
    }

    @GetMapping("/branding")
    public ResponseEntity<?> getBranding() {
        return ResponseEntity.ok(adminService.getBranding());
    }

    @PutMapping("/branding")
    public ResponseEntity<?> updateBranding(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.updateBranding(body));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        return ResponseEntity.ok(adminService.getStats());
    }
}
