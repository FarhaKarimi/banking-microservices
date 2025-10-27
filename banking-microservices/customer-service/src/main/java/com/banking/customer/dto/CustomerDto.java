package com.banking.customer.dto;

import com.banking.customer.entity.Address;
import com.banking.customer.entity.Customer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Customer Data Transfer Object")
public class CustomerDto {
    
    @Schema(description = "Customer ID", example = "1")
    private Long id;
    
    @Schema(description = "Customer first name", example = "Ali")
    private String firstName;
    
    @Schema(description = "Customer last name", example = "Ahmadi")
    private String lastName;
    
    @Schema(description = "National ID", example = "1234567890")
    private String nationalId;
    
    @Schema(description = "Email address", example = "ali.ahmadi@example.com")
    private String email;
    
    @Schema(description = "Phone number", example = "+98 912 345 6789")
    private String phoneNumber;
    
    @Schema(description = "Customer status", example = "ACTIVE")
    private Customer.CustomerStatus status;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Customer addresses")
    private List<AddressDto> addresses;
    
    public CustomerDto() {}
    
    public CustomerDto(Customer customer) {
        this.id = customer.getId();
        this.firstName = customer.getFirstName();
        this.lastName = customer.getLastName();
        this.nationalId = customer.getNationalId();
        this.email = customer.getEmail();
        this.phoneNumber = customer.getPhoneNumber();
        this.status = customer.getStatus();
        this.createdAt = customer.getCreatedAt();
        this.updatedAt = customer.getUpdatedAt();
        this.addresses = customer.getAddresses().stream()
                .map(AddressDto::new)
                .collect(Collectors.toList());
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getNationalId() {
        return nationalId;
    }
    
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public Customer.CustomerStatus getStatus() {
        return status;
    }
    
    public void setStatus(Customer.CustomerStatus status) {
        this.status = status;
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
    
    public List<AddressDto> getAddresses() {
        return addresses;
    }
    
    public void setAddresses(List<AddressDto> addresses) {
        this.addresses = addresses;
    }
    
    @Transient
    public String getFullName() {
        return firstName + " " + lastName;
    }
}