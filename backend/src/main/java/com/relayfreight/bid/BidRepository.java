package com.relayfreight.bid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByLegIdOrderByAmountAsc(Long legId);
    List<Bid> findByDriverId(Long driverId);
    boolean existsByLegIdAndDriverId(Long legId, Long driverId);
    List<Bid> findByLegIdAndStatusNot(Long legId, String status);
    List<Bid> findByShipmentId(Long shipmentId);
}
