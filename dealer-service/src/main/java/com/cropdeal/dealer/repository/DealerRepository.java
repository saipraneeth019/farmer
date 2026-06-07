package com.cropdeal.dealer.repository;

import com.cropdeal.dealer.model.Dealer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealerRepository extends JpaRepository<Dealer, Long> {
    List<Dealer> findBySubscribedCropTypeContainingIgnoreCase(String cropType);
    java.util.Optional<Dealer> findByEmail(String email);
}
