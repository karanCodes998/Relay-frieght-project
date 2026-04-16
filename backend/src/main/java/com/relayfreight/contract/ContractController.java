package com.relayfreight.contract;

import com.relayfreight.auth.DriverRepository;
import com.relayfreight.bid.BidRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    @Autowired ContractService contractService;
    @Autowired ContractRepository contractRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired BidRepository bidRepo;

    @GetMapping("/{bidId}")
    public ResponseEntity<?> getContract(@PathVariable Long bidId) {
        return contractService.getByBidId(bidId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body(Map.of("error", "Contract not found or not yet generated")));
    }

    @GetMapping("/my")
    public ResponseEntity<?> myContracts(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        var driver = driverRepo.findByUserId(userId).orElse(null);
        if (driver == null) return ResponseEntity.ok(List.of());

        // Find all accepted bids for this driver, then get their contracts
        List<Contract> contracts = bidRepo.findByDriverId(driver.getId()).stream()
                .filter(b -> "ACCEPTED".equals(b.getStatus()))
                .map(b -> contractRepo.findByBidId(b.getId()).orElse(null))
                .filter(c -> c != null)
                .collect(Collectors.toList());
        return ResponseEntity.ok(contracts);
    }
}
