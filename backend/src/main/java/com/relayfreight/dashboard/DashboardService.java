package com.relayfreight.dashboard;

import com.relayfreight.auth.DriverRepository;
import com.relayfreight.auth.UserRepository;
import com.relayfreight.bid.BidRepository;
import com.relayfreight.shipment.LegRepository;
import com.relayfreight.shipment.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired DashboardRepository dashRepo;
    @Autowired WidgetRepository widgetRepo;
    @Autowired ShipmentRepository shipmentRepo;
    @Autowired BidRepository bidRepo;
    @Autowired LegRepository legRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired UserRepository userRepo;

    public Dashboard create(Long userId, String name) {
        Dashboard d = new Dashboard();
        d.setUserId(userId);
        d.setName(name);
        d.setIsDefault(dashRepo.findByUserId(userId).isEmpty());
        return dashRepo.save(d);
    }

    public List<Dashboard> list(Long userId) {
        return dashRepo.findByUserId(userId);
    }

    public void delete(Long id) {
        widgetRepo.findByDashboardId(id).forEach(w -> widgetRepo.deleteById(w.getId()));
        dashRepo.deleteById(id);
    }

    public List<Map<String, Object>> getWidgetsWithData(Long dashboardId, Long userId) {
        return widgetRepo.findByDashboardId(dashboardId).stream().map(w -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("widget", w);
            m.put("data", getWidgetData(w, userId));
            return m;
        }).collect(Collectors.toList());
    }

    public Object getWidgetData(Widget widget, Long userId) {
        String role = userRepo.findById(userId).map(u -> u.getRole()).orElse("SHIPPER");
        Map<String, Object> result = new LinkedHashMap<>();

        switch (widget.getWidgetType()) {
            case "SHIPMENT_COUNT" -> {
                result.put("value", shipmentRepo.findByShipperIdOrderByPostedAtDesc(userId).size());
                result.put("label", "Total Shipments");
            }
            case "BID_COUNT" -> {
                if ("DRIVER".equals(role)) {
                    var driver = driverRepo.findByUserId(userId).orElse(null);
                    result.put("value", driver != null ? bidRepo.findByDriverId(driver.getId()).size() : 0);
                    result.put("label", "Total Bids Placed");
                } else {
                    long total = shipmentRepo.findByShipperIdOrderByPostedAtDesc(userId).stream()
                            .mapToLong(s -> bidRepo.findByShipmentId(s.getId()).size()).sum();
                    result.put("value", total);
                    result.put("label", "Bids Received");
                }
            }
            case "ACTIVE_LEGS" -> {
                long open = legRepo.findByStatus("OPEN").size();
                long assigned = legRepo.findByStatus("ASSIGNED").size();
                result.put("value", open + assigned);
                result.put("label", "Active Legs (Open + Assigned)");
            }
            case "REVENUE" -> {
                if ("DRIVER".equals(role)) {
                    var driver = driverRepo.findByUserId(userId).orElse(null);
                    double earnings = driver == null ? 0 : bidRepo.findByDriverId(driver.getId()).stream()
                            .filter(b -> "ACCEPTED".equals(b.getStatus()))
                            .mapToDouble(com.relayfreight.bid.Bid::getAmount).sum();
                    result.put("value", Math.round(earnings));
                    result.put("label", "Total Earnings (₹)");
                } else {
                    double spend = shipmentRepo.findByShipperIdOrderByPostedAtDesc(userId).stream()
                            .mapToDouble(s -> {
                                Long sid = s.getId();
                                return bidRepo.findByShipmentId(sid).stream()
                                        .filter(b -> "ACCEPTED".equals(b.getStatus()))
                                        .mapToDouble(com.relayfreight.bid.Bid::getAmount).sum();
                            }).sum();
                    result.put("value", Math.round(spend));
                    result.put("label", "Total Freight Spend (₹)");
                }
            }
            case "DRIVER_STATS" -> {
                var driver = driverRepo.findByUserId(userId).orElse(null);
                if (driver != null) {
                    result.put("rating", driver.getRating());
                    result.put("totalTrips", driver.getTotalTrips());
                    result.put("label", "Driver Performance");
                } else {
                    result.put("label", "No driver profile found");
                }
            }
            case "MAP_OVERVIEW" -> {
                var openLegs = legRepo.findByStatus("OPEN");
                result.put("legs", openLegs);
                result.put("legCount", openLegs.size());
                result.put("label", "Active Legs Overview");
            }
            default -> {
                result.put("value", 0);
                result.put("label", widget.getWidgetType());
            }
        }
        return result;
    }

    public Widget addWidget(Long dashboardId, Map<String, Object> req) {
        Widget w = new Widget();
        w.setDashboardId(dashboardId);
        w.setWidgetType((String) req.get("widgetType"));
        String title = (String) req.get("title");
        w.setTitle(title != null && !title.isBlank() ? title : (String) req.get("widgetType"));
        return widgetRepo.save(w);
    }

    public void deleteWidget(Long widgetId) {
        widgetRepo.deleteById(widgetId);
    }

    public Widget updateWidget(Long widgetId, Map<String, Object> req) {
        Widget w = widgetRepo.findById(widgetId).orElseThrow();
        if (req.containsKey("title")) w.setTitle((String) req.get("title"));
        if (req.containsKey("positionX")) w.setPositionX((Integer) req.get("positionX"));
        if (req.containsKey("positionY")) w.setPositionY((Integer) req.get("positionY"));
        return widgetRepo.save(w);
    }
}
