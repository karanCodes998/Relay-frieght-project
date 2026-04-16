package com.relayfreight.bid;

import com.relayfreight.auth.DriverRepository;
import com.relayfreight.contract.ContractService;
import com.relayfreight.notification.NotificationService;
import com.relayfreight.shipment.LegRepository;
import com.relayfreight.shipment.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BidService {

    @Autowired BidRepository bidRepo;
    @Autowired LegRepository legRepo;
    @Autowired ShipmentRepository shipmentRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired BidScoringService scoringService;
    @Autowired SimpMessagingTemplate ws;
    @Autowired RedisTemplate<String, String> redis;
    @Autowired NotificationService notifService;
    @Autowired @org.springframework.context.annotation.Lazy ContractService contractService;

    public Bid placeBid(Long driverUserId, Map<String, Object> req) {
        Long legId = Long.parseLong(req.get("legId").toString());
        var leg = legRepo.findById(legId)
                .orElseThrow(() -> new RuntimeException("Leg not found"));

        if (!"OPEN".equals(leg.getStatus()))
            throw new RuntimeException("This leg is no longer open for bidding");

        Boolean active = redis.hasKey("leg:" + legId + ":active");
        if (active == null || !active)
            throw new RuntimeException("Bid window has closed for this leg");

        var driver = driverRepo.findByUserId(driverUserId)
                .orElseThrow(() -> new RuntimeException("Driver profile not found. Please complete your profile."));

        if (bidRepo.existsByLegIdAndDriverId(legId, driver.getId()))
            throw new RuntimeException("You have already placed a bid on this leg");

        Bid bid = new Bid();
        bid.setLegId(legId);
        bid.setShipmentId(leg.getShipmentId());
        bid.setDriverId(driver.getId());
        bid.setAmount(Double.parseDouble(req.get("amount").toString()));
        bid.setNote(req.containsKey("note") ? (String) req.get("note") : null);
        bid = bidRepo.save(bid);

        // Broadcast updated bid list
        List<Bid> allBids = bidRepo.findByLegIdOrderByAmountAsc(legId);
        try { ws.convertAndSend("/topic/legs/" + legId + "/bids", allBids); } catch (Exception ignored) {}

        // Push updated score
        Map<String, Object> score = scoringService.score(legId);
        if (score != null) {
            try { ws.convertAndSend("/topic/legs/" + legId + "/score", score); } catch (Exception ignored) {}
        }

        // Notify shipper
        var shipment = shipmentRepo.findById(leg.getShipmentId()).orElse(null);
        if (shipment != null) {
            notifService.create(
                    shipment.getShipperId(),
                    "New Bid Received",
                    "A driver bid ₹" + String.format("%.0f", bid.getAmount()) +
                            " for " + leg.getFromCity() + " → " + leg.getToCity(),
                    "NEW_BID", bid.getId(), "BID");
        }
        return bid;
    }

    public Bid acceptBid(Long bidId, Long shipperUserId) {
        Bid bid = bidRepo.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));
        var leg = legRepo.findById(bid.getLegId())
                .orElseThrow(() -> new RuntimeException("Leg not found"));
        var shipment = shipmentRepo.findById(leg.getShipmentId())
                .orElseThrow(() -> new RuntimeException("Shipment not found"));

        if (!shipment.getShipperId().equals(shipperUserId))
            throw new RuntimeException("Not authorized to accept bids on this shipment");

        // Accept this bid
        bid.setStatus("ACCEPTED");
        bidRepo.save(bid);

        // Reject all other bids on this leg
        bidRepo.findByLegIdAndStatusNot(bid.getLegId(), "ACCEPTED").forEach(b -> {
            if (!b.getId().equals(bidId)) {
                b.setStatus("REJECTED");
                bidRepo.save(b);
                var losingDriver = driverRepo.findById(b.getDriverId()).orElse(null);
                if (losingDriver != null) {
                    notifService.create(
                            losingDriver.getUserId(),
                            "Bid Not Selected",
                            "Your bid for " + leg.getFromCity() + " → " + leg.getToCity() + " was not selected",
                            "BID_REJECTED", b.getId(), "BID");
                }
            }
        });

        // Update leg status
        leg.setStatus("ASSIGNED");
        legRepo.save(leg);

        // WebSocket broadcasts
        try {
            ws.convertAndSend("/topic/legs/" + leg.getId() + "/bids",
                    bidRepo.findByLegIdOrderByAmountAsc(leg.getId()));
            ws.convertAndSend("/topic/drivers/" + bid.getDriverId() + "/trips", bid);
        } catch (Exception ignored) {}

        // Generate contract
        try { contractService.generate(bid); } catch (Exception e) {
            System.err.println("Contract generation failed: " + e.getMessage());
        }

        // Notify winning driver
        var winDriver = driverRepo.findById(bid.getDriverId()).orElse(null);
        if (winDriver != null) {
            notifService.create(
                    winDriver.getUserId(),
                    "Bid Accepted! 🎉",
                    "Your bid of ₹" + String.format("%.0f", bid.getAmount()) +
                            " for " + leg.getFromCity() + " → " + leg.getToCity() + " was accepted",
                    "BID_ACCEPTED", bid.getId(), "BID");
        }
        return bid;
    }
}
