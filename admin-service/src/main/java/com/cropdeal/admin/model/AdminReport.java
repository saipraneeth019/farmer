package com.cropdeal.admin.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class AdminReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNumber;
    private String type;
    private LocalDate reportDate;
    private String generatedBy;
    private String summary;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public String getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
