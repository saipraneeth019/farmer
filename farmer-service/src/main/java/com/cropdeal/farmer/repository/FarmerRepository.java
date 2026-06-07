package com.cropdeal.farmer.repository;

import com.cropdeal.farmer.model.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    List<Farmer> findByCropTypeContainingIgnoreCase(String cropType);
    java.util.Optional<Farmer> findByEmail(String email);
}
