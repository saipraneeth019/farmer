package com.cropdeal.admin.repository;

import com.cropdeal.admin.model.DealerRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealerRatingRepository extends JpaRepository<DealerRating, Long> {
    List<DealerRating> findByDealerId(Long dealerId);
}
