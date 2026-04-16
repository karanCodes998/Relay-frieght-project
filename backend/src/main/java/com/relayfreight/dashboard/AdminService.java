package com.relayfreight.dashboard;

import com.relayfreight.auth.UserRepository;
import com.relayfreight.bid.BidRepository;
import com.relayfreight.contract.ContractRepository;
import com.relayfreight.shipment.LegRepository;
import com.relayfreight.shipment.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminService {

    @Autowired AdminSettingRepository settingRepo;
    @Autowired BrandingRepository brandingRepo;
    @Autowired UserRepository userRepo;
    @Autowired ShipmentRepository shipmentRepo;
    @Autowired BidRepository bidRepo;
    @Autowired LegRepository legRepo;
    @Autowired ContractRepository contractRepo;

    public Map<String, List<AdminSetting>> getAllSettings() {
        Map<String, List<AdminSetting>> grouped = new LinkedHashMap<>();
        settingRepo.findAll().forEach(s -> {
            String group = s.getSettingGroup() != null ? s.getSettingGroup() : "general";
            grouped.computeIfAbsent(group, k -> new ArrayList<>()).add(s);
        });
        return grouped;
    }

    public void updateSettings(Map<String, String> settings) {
        settings.forEach((key, value) -> {
            AdminSetting s = settingRepo.findBySettingKey(key).orElse(new AdminSetting());
            s.setSettingKey(key);
            s.setSettingValue(value);
            if (s.getSettingGroup() == null) {
                // Infer group from key prefix
                if (key.startsWith("mail")) s.setSettingGroup("mail");
                else s.setSettingGroup("general");
            }
            s.setUpdatedAt(LocalDateTime.now());
            settingRepo.save(s);
        });
    }

    public Branding getBranding() {
        return brandingRepo.findAll().stream().findFirst().orElseGet(() -> {
            Branding b = new Branding();
            return brandingRepo.save(b);
        });
    }

    public Branding updateBranding(Map<String, String> req) {
        Branding b = getBranding();
        if (req.containsKey("logoUrl"))       b.setLogoUrl(req.get("logoUrl"));
        if (req.containsKey("faviconUrl"))    b.setFaviconUrl(req.get("faviconUrl"));
        if (req.containsKey("primaryColor"))  b.setPrimaryColor(req.get("primaryColor"));
        if (req.containsKey("secondaryColor"))b.setSecondaryColor(req.get("secondaryColor"));
        if (req.containsKey("companyName"))   b.setCompanyName(req.get("companyName"));
        b.setUpdatedAt(LocalDateTime.now());
        return brandingRepo.save(b);
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers",      userRepo.count());
        stats.put("totalShipments",  shipmentRepo.count());
        stats.put("totalBids",       bidRepo.count());
        stats.put("totalContracts",  contractRepo.count());
        stats.put("activeLegs",      (long) legRepo.findByStatus("OPEN").size());
        stats.put("assignedLegs",    (long) legRepo.findByStatus("ASSIGNED").size());
        return stats;
    }
}
