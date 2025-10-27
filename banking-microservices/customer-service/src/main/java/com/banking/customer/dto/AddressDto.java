package com.banking.customer.dto;

import com.banking.customer.entity.Address;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Address Data Transfer Object")
public class AddressDto {
    
    @Schema(description = "Address ID", example = "1")
    private Long id;
    
    @Schema(description = "Street address", example = "123 Main Street")
    private String street;
    
    @Schema(description = "City", example = "Tehran")
    private String city;
    
    @Schema(description = "State/Province", example = "Tehran")
    private String state;
    
    @Schema(description = "Postal code", example = "12345")
    private String postalCode;
    
    @Schema(description = "Country", example = "Iran")
    private String country;
    
    @Schema(description = "Address type", example = "HOME")
    private Address.AddressType addressType;
    
    @Schema(description = "Is primary address", example = "true")
    private Boolean isPrimary;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
    
    public AddressDto() {}
    
    public AddressDto(Address address) {
        this.id = address.getId();
        this.street = address.getStreet();
        this.city = address.getCity();
        this.state = address.getState();
        this.postalCode = address.getPostalCode();
        this.country = address.getCountry();
        this.addressType = address.getAddressType();
        this.isPrimary = address.getIsPrimary();
        this.createdAt = address.getCreatedAt();
        this.updatedAt = address.getUpdatedAt();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getStreet() {
        return street;
    }
    
    public void setStreet(String street) {
        this.street = street;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getPostalCode() {
        return postalCode;
    }
    
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public Address.AddressType getAddressType() {
        return addressType;
    }
    
    public void setAddressType(Address.AddressType addressType) {
        this.addressType = addressType;
    }
    
    public Boolean getIsPrimary() {
        return isPrimary;
    }
    
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Transient
    public String getFullAddress() {
        return street + ", " + city + ", " + state + " " + postalCode + ", " + country;
    }
}