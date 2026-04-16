package com.relayfreight.shipment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LegExpiryScheduler {

    @Autowired LegRepository legRepo;
    @Autowired SimpMessagingTemplate ws;
    @Autowired RedisTemplate<String, String> redis;

    @Scheduled(fixedRate = 30000)
    public void checkExpiredLegs() {
        legRepo.findByStatus("OPEN").forEach(leg -> {
            String key = "leg:" + leg.getId() + ":active";
            Boolean exists = redis.hasKey(key);
            if (exists == null || !exists) {
                leg.setStatus("EXPIRED");
                legRepo.save(leg);
                try {
                    ws.convertAndSend("/topic/legs/" + leg.getId() + "/timer",
                            Map.of("status", "EXPIRED", "legId", leg.getId()));
                } catch (Exception ignored) {}
            }
        });
    }
}
