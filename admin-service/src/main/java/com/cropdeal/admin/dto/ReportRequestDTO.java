package com.cropdeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Request payload for creating an admin report")
public class ReportRequestDTO {

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotBlank(message = "Type is required")
    private String type;

    @NotNull(message = "Report date is required")
    private LocalDate reportDate;

    @NotBlank(message = "Summary is required")
    private String summary;

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
