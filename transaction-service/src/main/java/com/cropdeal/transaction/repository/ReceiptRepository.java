package com.cropdeal.transaction.repository;

import com.cropdeal.transaction.model.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    List<Receipt> findByFarmerId(Long farmerId);
}
