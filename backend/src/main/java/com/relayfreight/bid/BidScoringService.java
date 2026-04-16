package com.relayfreight.bid;

import com.relayfreight.auth.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BidScoringService {

    @Autowired BidRepository bidRepo;
    @Autowired DriverRepository driverRepo;

    public Map<String, Object> score(Long legId) {
        List<Bid> bids = bidRepo.findByLegIdOrderByAmountAsc(legId);
        if (bids.isEmpty()) return null;

        double minBid = bids.stream().mapToDouble(Bid::getAmount).min().orElse(0);
        double maxBid = bids.stream().mapToDouble(Bid::getAmount).max().orElse(0);
        double avgBid = bids.stream().mapToDouble(Bid::getAmount).average().orElse(0);
        double range  = maxBid - minBid;
        if (range == 0) range = 1;

        double priceScore = 1.0 - (avgBid - minBid) / range;

        double avgRating = bids.stream().mapToDouble(b ->
                driverRepo.findById(b.getDriverId())
                        .map(d -> d.getRating() != null ? d.getRating() : 5.0)
                        .orElse(5.0)
        ).average().orElse(5.0);
        double ratingScore = avgRating / 5.0;

        double supplyScore = Math.min(bids.size() / 3.0, 1.0);

        double finalScore = (priceScore * 0.35 + ratingScore * 0.40 + supplyScore * 0.25) * 10;

        String recommendation;
        if (finalScore >= 7.5) recommendation = "Excellent — strong competition, accept now";
        else if (finalScore >= 5.0) recommendation = "Good — consider accepting";
        else recommendation = "Low competition — wait for more bids";

        Map<String, Object> result = new HashMap<>();
        result.put("priceScore",  round1(priceScore  * 10));
        result.put("ratingScore", round1(ratingScore * 10));
        result.put("supplyScore", round1(supplyScore * 10));
        result.put("finalScore",  round1(finalScore));
        result.put("recommendation", recommendation);
        result.put("bidCount", bids.size());
        result.put("lowestBid", minBid);
        result.put("highestBid", maxBid);
        return result;
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
