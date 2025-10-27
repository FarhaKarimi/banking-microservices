package com.banking.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request for updating customer information")
public class UpdateCustomerRequest {
    
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Schema(description = "Customer first name", example = "Ali")
    private String firstName;
    
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    @Schema(description = "Customer last name", example = "Ahmadi")
    private String lastName;
    
    @Pattern(regexp = "^\\d{10}$", message = "National ID must be exactly 10 digits")
    @Schema(description = "National ID (10 digits)", example = "1234567890")
    private String nationalId;
    
    @Email(message = "Email should be valid")
    @Schema(description = "Email address", example = "ali.ahmadi@example.com")
    private String email;
    
    @Pattern(regexp = "^\\+?[0-9\\s-()]{10,15}$", message = "Phone number should be valid")
    @Schema(description = "Phone number", example = "+98 912 345 6789")
    private String phoneNumber;
    
    // Constructors
    public UpdateCustomerRequest() {}
    
    // Getters and Setters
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
}