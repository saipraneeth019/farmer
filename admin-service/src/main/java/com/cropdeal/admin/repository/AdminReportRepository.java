package com.cropdeal.admin.repository;

import com.cropdeal.admin.model.AdminReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AdminReportRepository extends JpaRepository<AdminReport, Long> {
    List<AdminReport> findByOrderNumber(String orderNumber);
    List<AdminReport> findByType(String type);
    List<AdminReport> findByReportDateBetween(LocalDate from, LocalDate to);
}
