package com.relayfreight.shipment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShipmentService {

    @Autowired ShipmentRepository shipmentRepo;
    @Autowired LegRepository legRepo;
    @Autowired RelayService relayService;

    public Map<String, Object> create(Long shipperId, Map<String, Object> req) {
        Shipment s = new Shipment();
        s.setShipperId(shipperId);
        s.setOrigin((String) req.get("origin"));
        s.setDestination((String) req.get("destination"));
        s.setCargoType((String) req.get("cargoType"));
        s.setWeight(Double.parseDouble(req.get("weight").toString()));
        s.setDepartureTime(LocalDateTime.parse((String) req.get("departureTime")));
        s.setStatus("ACTIVE");
        s = shipmentRepo.save(s);

        List<Leg> legs = relayService.buildLegs(s);

        double totalDist  = legs.stream().mapToDouble(Leg::getDistanceKm).sum();
        double totalHours = legs.stream().mapToDouble(Leg::getEstimatedHours).sum();
        s.setTotalDistanceKm(Math.round(totalDist  * 10.0) / 10.0);
        s.setEstimatedHours (Math.round(totalHours * 10.0) / 10.0);
        s.setUpdatedAt(LocalDateTime.now());
        shipmentRepo.save(s);

        Map<String, Object> result = new HashMap<>();
        result.put("shipment", s);
        result.put("legs", legs);
        return result;
    }

    public List<Map<String, Object>> listByShipper(Long shipperId) {
        List<Map<String, Object>> out = new ArrayList<>();
        shipmentRepo.findByShipperIdOrderByPostedAtDesc(shipperId).forEach(s -> {
            Map<String, Object> m = new HashMap<>();
            m.put("shipment", s);
            m.put("legs", legRepo.findByShipmentIdOrderBySequenceOrder(s.getId()));
            out.add(m);
        });
        return out;
    }

    public Map<String, Object> getDetail(Long id) {
        Shipment s = shipmentRepo.findById(id).orElseThrow(() -> new RuntimeException("Shipment not found"));
        Map<String, Object> result = new HashMap<>();
        result.put("shipment", s);
        result.put("legs", legRepo.findByShipmentIdOrderBySequenceOrder(id));
        return result;
    }

    public void cancel(Long id, Long shipperId) {
        Shipment s = shipmentRepo.findById(id).orElseThrow(() -> new RuntimeException("Shipment not found"));
        if (!s.getShipperId().equals(shipperId)) throw new RuntimeException("Not authorized");
        s.setStatus("CANCELLED");
        s.setUpdatedAt(LocalDateTime.now());
        shipmentRepo.save(s);
        legRepo.findByShipmentIdOrderBySequenceOrder(id).forEach(leg -> {
            if ("OPEN".equals(leg.getStatus())) {
                leg.setStatus("EXPIRED");
                legRepo.save(leg);
            }
        });
    }
}
