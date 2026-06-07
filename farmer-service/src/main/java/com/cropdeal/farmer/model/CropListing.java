package com.cropdeal.farmer.model;

import jakarta.persistence.*;

@Entity
public class CropListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cropCategory;
    private String cropName;
    private double quantity;
    private String unit;
    private String location;
    private Long farmerId;
    private String status = "AVAILABLE";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCropCategory() { return cropCategory; }
    public void setCropCategory(String cropCategory) { this.cropCategory = cropCategory; }

    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
