package com.banking.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Customer Statistics Data")
public class CustomerStatisticsDto {
    
    @Schema(description = "Total number of customers", example = "1000")
    private long totalCustomers;
    
    @Schema(description = "Number of active customers", example = "950")
    private long activeCustomers;
    
    public CustomerStatisticsDto() {}
    
    public CustomerStatisticsDto(long totalCustomers, long activeCustomers) {
        this.totalCustomers = totalCustomers;
        this.activeCustomers = activeCustomers;
    }
    
    public long getTotalCustomers() {
        return totalCustomers;
    }
    
    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }
    
    public long getActiveCustomers() {
        return activeCustomers;
    }
    
    public void setActiveCustomers(long activeCustomers) {
        this.activeCustomers = activeCustomers;
    }
    
    @Schema(description = "Number of inactive customers", example = "50")
    public long getInactiveCustomers() {
        return totalCustomers - activeCustomers;
    }
}