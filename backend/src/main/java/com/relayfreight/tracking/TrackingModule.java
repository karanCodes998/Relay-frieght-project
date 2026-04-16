package com.relayfreight.tracking;

import com.relayfreight.bid.BidRepository;
import com.relayfreight.contract.ContractService;
import com.relayfreight.shipment.LegRepository;
import com.relayfreight.shipment.ShipmentRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

// ── Hardcoded route waypoints (Delhi → Mumbai) ────────────────────────────────
class RouteCoords {
    static final double[][] WAYPOINTS = {
        {28.6139, 77.2090}, {27.8974, 76.6036}, {27.3316, 76.6174},
        {26.4499, 75.2237}, {25.7863, 74.6413}, {25.1147, 73.9125},
        {24.5854, 73.7125}, {23.8409, 72.7311}, {23.2220, 72.6401},
        {23.0225, 72.5714}, {22.3072, 73.1812}, {21.8267, 73.4897},
        {21.1702, 72.8311}, {20.9042, 72.8591}, {20.3893, 72.9106},
        {20.0070, 73.7710}, {19.9975, 73.7898}, {19.5649, 73.4027},
        {19.2183, 73.0965}, {19.0760, 72.8777}
    };
}

@Service
class TrackingService {

    @Autowired ShipmentRepository shipmentRepo;
    @Autowired LegRepository legRepo;
    @Autowired BidRepository bidRepo;
    @Autowired ContractService contractService;

    public Map<String, Object> getTrackingData(Long shipmentId) {
        var shipment = shipmentRepo.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));
        var legs = legRepo.findByShipmentIdOrderBySequenceOrder(shipmentId);

        List<Map<String, Object>> legDetails = legs.stream().map(leg -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("leg", leg);
            var acceptedBid = bidRepo.findByLegIdOrderByAmountAsc(leg.getId()).stream()
                    .filter(b -> "ACCEPTED".equals(b.getStatus()))
                    .findFirst().orElse(null);
            m.put("assignedBid", acceptedBid);
            if (acceptedBid != null) {
                contractService.getByBidId(acceptedBid.getId()).ifPresent(c -> m.put("contract", c));
            }
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("shipment", shipment);
        result.put("legs", legDetails);
        result.put("routeCoords", RouteCoords.WAYPOINTS);
        return result;
    }

    public Map<String, Object> getCurrentPosition(Long shipmentId) {
        double totalPoints = RouteCoords.WAYPOINTS.length - 1;
        double elapsed = (System.currentTimeMillis() % 3600000) / 3600000.0;
        int idx = (int) Math.min(elapsed * totalPoints, totalPoints - 1);
        double[] pos = RouteCoords.WAYPOINTS[idx];
        return Map.of("lat", pos[0], "lng", pos[1], "progress", elapsed, "waypointIndex", idx);
    }

    public void startTrip(Long shipmentId) {
        var shipment = shipmentRepo.findById(shipmentId).orElseThrow();
        shipment.setStatus("IN_TRANSIT");
        shipment.setUpdatedAt(LocalDateTime.now());
        shipmentRepo.save(shipment);
    }

    public void completeLeg(Long shipmentId) {
        var legs = legRepo.findByShipmentIdOrderBySequenceOrder(shipmentId);
        // Mark first ASSIGNED leg as COMPLETED
        legs.stream().filter(l -> "ASSIGNED".equals(l.getStatus())).findFirst().ifPresent(leg -> {
            leg.setStatus("COMPLETED");
            legRepo.save(leg);
        });
        // Check if all legs done
        boolean allDone = legRepo.findByShipmentIdOrderBySequenceOrder(shipmentId)
                .stream().allMatch(l -> "COMPLETED".equals(l.getStatus()) || "EXPIRED".equals(l.getStatus()));
        if (allDone) {
            var shipment = shipmentRepo.findById(shipmentId).orElseThrow();
            shipment.setStatus("COMPLETED");
            shipment.setUpdatedAt(LocalDateTime.now());
            shipmentRepo.save(shipment);
        }
    }
}

@RestController
@RequestMapping("/api/tracking")
class TrackingController {

    @Autowired TrackingService trackingService;

    @GetMapping("/{shipmentId}")
    public ResponseEntity<?> track(@PathVariable Long shipmentId) {
        try {
            return ResponseEntity.ok(trackingService.getTrackingData(shipmentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{shipmentId}/position")
    public ResponseEntity<?> position(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(trackingService.getCurrentPosition(shipmentId));
    }

    @PostMapping("/{shipmentId}/start")
    public ResponseEntity<?> start(@PathVariable Long shipmentId, HttpServletRequest req) {
        try {
            trackingService.startTrip(shipmentId);
            return ResponseEntity.ok(Map.of("message", "Trip started"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{shipmentId}/complete")
    public ResponseEntity<?> complete(@PathVariable Long shipmentId, HttpServletRequest req) {
        try {
            trackingService.completeLeg(shipmentId);
            return ResponseEntity.ok(Map.of("message", "Leg completed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
