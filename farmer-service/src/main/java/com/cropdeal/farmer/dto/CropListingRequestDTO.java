package com.cropdeal.farmer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request payload for publishing a crop listing")
public class CropListingRequestDTO {

    @NotBlank(message = "Crop category is required")
    @Schema(description = "Category: Vegetables or Fruits", example = "Vegetables")
    private String cropCategory;

    @NotBlank(message = "Crop name is required")
    @Schema(description = "Name of the crop", example = "Tomato")
    private String cropName;

    @Positive(message = "Quantity must be positive")
    @Schema(description = "Available quantity", example = "100")
    private double quantity;

    @NotBlank(message = "Unit is required")
    @Schema(description = "Unit of measurement", example = "kg")
    private String unit;

    @Schema(description = "Farm location", example = "Bangalore")
    private String location;

    @Schema(description = "Farmer ID", example = "1")
    private Long farmerId;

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
}
