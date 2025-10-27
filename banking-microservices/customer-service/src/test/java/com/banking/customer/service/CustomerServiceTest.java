package com.banking.customer.service;

import com.banking.customer.dto.CreateCustomerRequest;
import com.banking.customer.dto.CustomerDto;
import com.banking.customer.entity.Customer;
import com.banking.customer.exception.CustomerNotFoundException;
import com.banking.customer.exception.DuplicateResourceException;
import com.banking.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CreateCustomerRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateCustomerRequest(
            "Ali", "Ahmadi", "1234567890", "ali.ahmadi@example.com", "+98 912 345 6789"
        );
    }

    @Test
    void createCustomer_WithValidRequest_ShouldReturnCustomerDto() {
        // Given
        Customer savedCustomer = new Customer("Ali", "Ahmadi", "1234567890", 
                                           "ali.ahmadi@example.com", "+98 912 345 6789");
        savedCustomer.setId(1L);
        
        when(customerRepository.existsByNationalId("1234567890")).thenReturn(false);
        when(customerRepository.existsByEmail("ali.ahmadi@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        // When
        CustomerDto result = customerService.createCustomer(validRequest);

        // Then
        assertNotNull(result);
        assertEquals("Ali", result.getFirstName());
        assertEquals("Ahmadi", result.getLastName());
        assertEquals("1234567890", result.getNationalId());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_WithDuplicateNationalId_ShouldThrowException() {
        // Given
        when(customerRepository.existsByNationalId("1234567890")).thenReturn(true);

        // When & Then
        assertThrows(DuplicateResourceException.class, 
                    () -> customerService.createCustomer(validRequest));
        
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomer_WithDuplicateEmail_ShouldThrowException() {
        // Given
        when(customerRepository.existsByNationalId("1234567890")).thenReturn(false);
        when(customerRepository.existsByEmail("ali.ahmadi@example.com")).thenReturn(true);

        // When & Then
        assertThrows(DuplicateResourceException.class, 
                    () -> customerService.createCustomer(validRequest));
        
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerById_WithExistingId_ShouldReturnCustomerDto() {
        // Given
        Long customerId = 1L;
        Customer customer = new Customer("Ali", "Ahmadi", "1234567890", 
                                       "ali.ahmadi@example.com", "+98 912 345 6789");
        customer.setId(customerId);
        
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        // When
        CustomerDto result = customerService.getCustomerById(customerId);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getId());
        assertEquals("Ali", result.getFirstName());
        verify(customerRepository).findById(customerId);
    }

    @Test
    void getCustomerById_WithNonExistingId_ShouldThrowException() {
        // Given
        Long customerId = 999L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(CustomerNotFoundException.class, 
                    () -> customerService.getCustomerById(customerId));
        
        verify(customerRepository).findById(customerId);
    }

    @Test
    void customerExists_WithExistingCustomer_ShouldReturnTrue() {
        // Given
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(true);

        // When
        boolean exists = customerService.customerExists(customerId);

        // Then
        assertTrue(exists);
        verify(customerRepository).existsById(customerId);
    }

    @Test
    void customerExists_WithNonExistingCustomer_ShouldReturnFalse() {
        // Given
        Long customerId = 999L;
        when(customerRepository.existsById(customerId)).thenReturn(false);

        // When
        boolean exists = customerService.customerExists(customerId);

        // Then
        assertFalse(exists);
        verify(customerRepository).existsById(customerId);
    }
}