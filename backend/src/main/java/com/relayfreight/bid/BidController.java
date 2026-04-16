package com.relayfreight.bid;

import com.relayfreight.auth.DriverRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    @Autowired BidService bidService;
    @Autowired BidRepository bidRepo;
    @Autowired BidScoringService scoringService;
    @Autowired DriverRepository driverRepo;

    @PostMapping
    public ResponseEntity<?> place(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = (Long) req.getAttribute("userId");
        try {
            return ResponseEntity.ok(bidService.placeBid(userId, body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> byLeg(@RequestParam Long legId) {
        return ResponseEntity.ok(bidRepo.findByLegIdOrderByAmountAsc(legId));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id, HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        try {
            return ResponseEntity.ok(bidService.acceptBid(id, userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myBids(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        var driver = driverRepo.findByUserId(userId).orElse(null);
        if (driver == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(bidRepo.findByDriverId(driver.getId()));
    }

    @GetMapping("/score/{legId}")
    public ResponseEntity<?> score(@PathVariable Long legId) {
        var result = scoringService.score(legId);
        if (result == null) return ResponseEntity.ok(Map.of("message", "No bids yet"));
        return ResponseEntity.ok(result);
    }
}
