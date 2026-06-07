package com.cropdeal.farmer.repository;

import com.cropdeal.farmer.model.CropListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface CropListingRepository extends JpaRepository<CropListing, Long> {
    List<CropListing> findByFarmerId(Long farmerId);
    List<CropListing> findByCropNameContainingIgnoreCase(String cropName);
    List<CropListing> findByStatus(String status);
    @Transactional
    void deleteByFarmerId(Long farmerId);
}
