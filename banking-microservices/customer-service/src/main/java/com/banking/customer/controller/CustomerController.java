package com.banking.customer.controller;

import com.banking.customer.dto.*;
import com.banking.customer.entity.Customer;
import com.banking.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer Management", description = "API for managing customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    private final CustomerService customerService;
    
    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    
    @PostMapping
    @Operation(summary = "Create a new customer", description = "Creates a new customer with the provided information")
    public ResponseEntity<CustomerDto> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        
        CustomerDto customer = customerService.createCustomer(request);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Retrieves customer information by customer ID")
    public ResponseEntity<CustomerDto> getCustomerById(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id) {
        
        CustomerDto customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }
    
    @GetMapping("/national-id/{nationalId}")
    @Operation(summary = "Get customer by national ID", description = "Retrieves customer information by national ID")
    public ResponseEntity<CustomerDto> getCustomerByNationalId(
            @Parameter(description = "National ID (10 digits)", required = true) @PathVariable String nationalId) {
        
        CustomerDto customer = customerService.getCustomerByNationalId(nationalId);
        return ResponseEntity.ok(customer);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update customer", description = "Updates customer information")
    public ResponseEntity<CustomerDto> updateCustomer(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        
        CustomerDto customer = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(customer);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete customer", description = "Deletes a customer by ID")
    public ResponseEntity<Void> deleteCustomer(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id) {
        
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieves all customers with pagination")
    public ResponseEntity<Page<CustomerDto>> getAllCustomers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<CustomerDto> customers = customerService.getAllCustomers(pageable);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search customers", description = "Search customers by name, email, or national ID")
    public ResponseEntity<Page<CustomerDto>> searchCustomers(
            @Parameter(description = "Search term", required = true) @RequestParam String searchTerm,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<CustomerDto> customers = customerService.searchCustomers(searchTerm, pageable);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get customers by status", description = "Retrieves customers filtered by status")
    public ResponseEntity<Page<CustomerDto>> getCustomersByStatus(
            @Parameter(description = "Customer status", required = true) @PathVariable Customer.CustomerStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<CustomerDto> customers = customerService.getCustomersByStatus(status, pageable);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active customers", description = "Retrieves list of all active customers")
    public ResponseEntity<java.util.List<CustomerDto>> getActiveCustomers() {
        
        java.util.List<CustomerDto> customers = customerService.getActiveCustomers();
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "Get customer statistics", description = "Retrieves customer statistics and counts")
    public ResponseEntity<CustomerStatisticsDto> getCustomerStatistics() {
        
        CustomerStatisticsDto statistics = customerService.getCustomerStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @GetMapping("/exists/{id}")
    @Operation(summary = "Check if customer exists", description = "Checks if a customer exists by ID")
    public ResponseEntity<Map<String, Boolean>> customerExists(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id) {
        
        boolean exists = customerService.customerExists(id);
        Map<String, Boolean> response = new java.util.HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }
}