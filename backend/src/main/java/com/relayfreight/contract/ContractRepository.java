package com.relayfreight.contract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    Optional<Contract> findByBidId(Long bidId);
    List<Contract> findByDriverName(String driverName);
}
