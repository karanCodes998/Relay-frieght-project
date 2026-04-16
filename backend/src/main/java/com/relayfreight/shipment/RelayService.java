package com.relayfreight.shipment;

import com.relayfreight.auth.DriverRepository;
import com.relayfreight.core.Constants;
import com.relayfreight.core.Utils;
import com.relayfreight.notification.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class RelayService {

    @Autowired LegRepository legRepo;
    @Autowired SimpMessagingTemplate ws;
    @Autowired DriverRepository driverRepo;
    @Autowired RedisTemplate<String, String> redis;
    @Autowired NotificationService notifService;

    public List<Leg> buildLegs(Shipment shipment) {
        String origin = shipment.getOrigin();
        String destination = shipment.getDestination();
        double[] originCoords = CityCoordinates.get(origin);
        double[] destCoords   = CityCoordinates.get(destination);

        if (originCoords == null) throw new RuntimeException("Origin city not found: " + origin);
        if (destCoords   == null) throw new RuntimeException("Destination city not found: " + destination);

        double totalDist = Utils.haversine(originCoords[0], originCoords[1], destCoords[0], destCoords[1]);
        List<String> stops = new ArrayList<>();
        stops.add(origin);

        if (totalDist >= Constants.RELAY_SPLIT_DISTANCE_KM) {
            String current = origin;
            double[] currentCoords = originCoords;

            for (int hop = 0; hop < 10; hop++) {
                double distToDest = Utils.haversine(currentCoords[0], currentCoords[1], destCoords[0], destCoords[1]);
                if (distToDest < Constants.RELAY_SPLIT_DISTANCE_KM) break;

                String bestCity = null;
                double bestScore = Double.MAX_VALUE;

                for (Map.Entry<String, double[]> entry : CityCoordinates.CITIES.entrySet()) {
                    String city = entry.getKey();
                    double[] coords = entry.getValue();
                    if (stops.contains(city) || city.equals(destination)) continue;

                    double distFromCurrent = Utils.haversine(currentCoords[0], currentCoords[1], coords[0], coords[1]);
                    if (distFromCurrent < 250 || distFromCurrent > 700) continue;

                    double crossTrack = Utils.crossTrackDistance(
                            coords[0], coords[1],
                            currentCoords[0], currentCoords[1],
                            destCoords[0], destCoords[1]);
                    if (crossTrack > Constants.CORRIDOR_KM) continue;

                    // Score: prefer cities ~500 km from current, close to straight path
                    double score = Math.abs(distFromCurrent - Constants.LEG_TARGET_KM) + crossTrack * 0.5;
                    if (score < bestScore) {
                        bestScore = score;
                        bestCity = city;
                    }
                }

                if (bestCity == null) break;
                stops.add(bestCity);
                currentCoords = CityCoordinates.get(bestCity);
                current = bestCity;
            }
        }
        stops.add(destination);

        // Build leg entities
        List<Leg> legs = new ArrayList<>();
        for (int i = 0; i < stops.size() - 1; i++) {
            String from = stops.get(i);
            String to   = stops.get(i + 1);
            double[] fromCoords = CityCoordinates.get(from);
            double[] toCoords   = CityCoordinates.get(to);
            double dist = Utils.haversine(fromCoords[0], fromCoords[1], toCoords[0], toCoords[1]);

            Leg leg = new Leg();
            leg.setShipmentId(shipment.getId());
            leg.setSequenceOrder(i + 1);
            leg.setFromCity(from);
            leg.setToCity(to);
            leg.setFromLat(fromCoords[0]);
            leg.setFromLng(fromCoords[1]);
            leg.setToLat(toCoords[0]);
            leg.setToLng(toCoords[1]);
            leg.setDistanceKm(Math.round(dist * 10.0) / 10.0);
            leg.setEstimatedHours(Math.round((dist / Constants.AVG_SPEED_KMH) * 10.0) / 10.0);
            leg.setStatus("OPEN");
            leg.setBidWindowStart(LocalDateTime.now());
            leg.setBidWindowEnd(LocalDateTime.now().plusMinutes(Constants.BID_WINDOW_MINUTES));
            leg = legRepo.save(leg);

            // Store Redis TTL key for bid window
            redis.opsForValue().set("leg:" + leg.getId() + ":active", "1",
                    Constants.BID_WINDOW_SECONDS, TimeUnit.SECONDS);

            legs.add(leg);
            broadcastNewLeg(leg);
        }
        return legs;
    }

    void broadcastNewLeg(Leg leg) {
        driverRepo.findByIsAvailableTrue().forEach(driver -> {
            if (driver.getCity() == null) return;
            double[] driverCoords = CityCoordinates.get(driver.getCity());
            if (driverCoords == null) return;
            double dist = Utils.haversine(driverCoords[0], driverCoords[1], leg.getFromLat(), leg.getFromLng());
            if (dist <= Constants.NEARBY_DRIVER_RADIUS_KM) {
                try { ws.convertAndSend("/topic/drivers/" + driver.getId() + "/legs", leg); } catch (Exception ignored) {}
                notifService.create(driver.getUserId(),
                        "New Leg Available",
                        "Leg from " + leg.getFromCity() + " to " + leg.getToCity() + " is open for bidding",
                        "NEW_LEG", leg.getId(), "LEG");
            }
        });
    }
}
