package com.relayfreight.contract;

import com.relayfreight.auth.DriverRepository;
import com.relayfreight.auth.UserRepository;
import com.relayfreight.bid.Bid;
import com.relayfreight.bid.BidRepository;
import com.relayfreight.shipment.LegRepository;
import com.relayfreight.shipment.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class ContractService {

    @Autowired ContractRepository contractRepo;
    @Autowired BidRepository bidRepo;
    @Autowired LegRepository legRepo;
    @Autowired ShipmentRepository shipmentRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired UserRepository userRepo;

    public Contract generate(Bid bid) {
        // Return existing contract if already generated
        Optional<Contract> existing = contractRepo.findByBidId(bid.getId());
        if (existing.isPresent()) return existing.get();

        var leg      = legRepo.findById(bid.getLegId()).orElseThrow(() -> new RuntimeException("Leg not found"));
        var shipment = shipmentRepo.findById(leg.getShipmentId()).orElseThrow(() -> new RuntimeException("Shipment not found"));
        var driver   = driverRepo.findById(bid.getDriverId()).orElseThrow(() -> new RuntimeException("Driver not found"));
        var driverUser  = userRepo.findById(driver.getUserId()).orElseThrow(() -> new RuntimeException("Driver user not found"));
        var shipperUser = userRepo.findById(shipment.getShipperId()).orElseThrow(() -> new RuntimeException("Shipper not found"));

        Contract c = new Contract();
        c.setBidId(bid.getId());
        c.setLegId(leg.getId());

        String year = String.valueOf(LocalDateTime.now().getYear());
        c.setContractNumber("CNT-" + year + "-" + String.format("%06d", new Random().nextInt(999999) + 1));

        c.setShipperName(shipperUser.getName());
        c.setShipperPhone(shipperUser.getPhone());
        c.setDriverName(driverUser.getName());
        c.setDriverPhone(driver.getPhone() != null ? driver.getPhone() : driverUser.getPhone());
        c.setTruckNumber(driver.getTruckNumber());
        c.setDriverRating(driver.getRating());

        c.setFromCity(leg.getFromCity());
        c.setToCity(leg.getToCity());
        c.setFromLat(leg.getFromLat());
        c.setFromLng(leg.getFromLng());
        c.setToLat(leg.getToLat());
        c.setToLng(leg.getToLng());
        c.setDistanceKm(leg.getDistanceKm());
        c.setEstimatedHours(leg.getEstimatedHours());

        c.setCargoType(shipment.getCargoType());
        c.setWeight(shipment.getWeight());
        c.setFreightAmount(bid.getAmount());
        c.setDepartureTime(shipment.getDepartureTime());

        c.setClauses(buildClauses(bid.getAmount()));
        c.setStatus("ACTIVE");

        return contractRepo.save(c);
    }

    private String buildClauses(Double amount) {
        double penalty = Math.round(amount * 0.10);
        return "["
            + "{\"no\":1,\"title\":\"Relay Handoff Obligation\","
            +  "\"text\":\"Driver must complete handoff within plus or minus 30 minutes of the agreed departure time. Failure to do so may attract a penalty as per Motor Vehicles Act 1988.\"},"
            + "{\"no\":2,\"title\":\"Cargo Integrity\","
            +  "\"text\":\"The driver is fully liable for any damage to or loss of cargo during transit, up to a maximum of Rs. 10,00,000. Driver must verify cargo condition at pickup.\"},"
            + "{\"no\":3,\"title\":\"Cancellation Penalty\","
            +  "\"text\":\"If the driver cancels after bid acceptance, a penalty of Rs. " + String.format("%.0f", penalty) + " (10 percent of freight amount) shall be deducted from future payments.\"},"
            + "{\"no\":4,\"title\":\"Payment Terms\","
            +  "\"text\":\"Full freight payment of Rs. " + String.format("%.0f", amount) + " will be released within 24 hours of GPS-confirmed handoff completion at the destination relay point.\"},"
            + "{\"no\":5,\"title\":\"Governing Law\","
            +  "\"text\":\"All disputes arising under this contract shall be governed by Indian Law and the Motor Vehicles Act, 1988, under the jurisdiction of competent Indian courts.\"}"
            + "]";
    }

    public Optional<Contract> getByBidId(Long bidId) {
        return contractRepo.findByBidId(bidId);
    }
}
