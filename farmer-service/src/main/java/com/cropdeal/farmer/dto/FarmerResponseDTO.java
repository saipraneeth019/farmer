package com.cropdeal.farmer.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Farmer profile response")
public class FarmerResponseDTO {

    @Schema(description = "Farmer ID")
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String location;
    private String cropType;
    private String accountNumber;
    private boolean active;

    public FarmerResponseDTO() {}

    public FarmerResponseDTO(Long id, String name, String email, String phone,
                              String location, String cropType, String accountNumber, boolean active) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.location = location;
        this.cropType = cropType;
        this.accountNumber = accountNumber;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
