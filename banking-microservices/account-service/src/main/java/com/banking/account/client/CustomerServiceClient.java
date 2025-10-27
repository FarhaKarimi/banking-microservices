package com.banking.account.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerServiceClient {
    
    @GetMapping("/api/customers/{customerId}/exists")
    ResponseEntity<java.util.Map<String, Boolean>> customerExists(@PathVariable("customerId") Long customerId);
}