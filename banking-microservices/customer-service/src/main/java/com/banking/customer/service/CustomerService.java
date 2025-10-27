package com.banking.customer.service;

import com.banking.customer.dto.*;
import com.banking.customer.entity.Address;
import com.banking.customer.entity.Customer;
import com.banking.customer.exception.CustomerNotFoundException;
import com.banking.customer.exception.DuplicateResourceException;
import com.banking.customer.repository.AddressRepository;
import com.banking.customer.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);
    
    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    
    @Autowired
    public CustomerService(CustomerRepository customerRepository, AddressRepository addressRepository) {
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
    }
    
    /**
     * Create a new customer
     */
    public CustomerDto createCustomer(CreateCustomerRequest request) {
        logger.info("Creating customer with national ID: {}", request.getNationalId());
        
        // Check for duplicate national ID
        if (customerRepository.existsByNationalId(request.getNationalId())) {
            throw new DuplicateResourceException("Customer with national ID " + request.getNationalId() + " already exists");
        }
        
        // Check for duplicate email
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Customer with email " + request.getEmail() + " already exists");
        }
        
        Customer customer = new Customer(
                request.getFirstName(),
                request.getLastName(),
                request.getNationalId(),
                request.getEmail(),
                request.getPhoneNumber()
        );
        
        Customer savedCustomer = customerRepository.save(customer);
        logger.info("Customer created successfully with ID: {}", savedCustomer.getId());
        
        return new CustomerDto(savedCustomer);
    }
    
    /**
     * Get customer by ID
     */
    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long id) {
        logger.debug("Fetching customer with ID: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
        
        return new CustomerDto(customer);
    }
    
    /**
     * Get customer by national ID
     */
    @Transactional(readOnly = true)
    public CustomerDto getCustomerByNationalId(String nationalId) {
        logger.debug("Fetching customer with national ID: {}", nationalId);
        Customer customer = customerRepository.findByNationalId(nationalId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with national ID: " + nationalId));
        
        return new CustomerDto(customer);
    }
    
    /**
     * Update customer information
     */
    public CustomerDto updateCustomer(Long id, UpdateCustomerRequest request) {
        logger.info("Updating customer with ID: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
        
        // Check for duplicate national ID if changed
        if (request.getNationalId() != null && !request.getNationalId().equals(customer.getNationalId())) {
            if (customerRepository.existsByNationalId(request.getNationalId())) {
                throw new DuplicateResourceException("Customer with national ID " + request.getNationalId() + " already exists");
            }
            customer.setNationalId(request.getNationalId());
        }
        
        // Check for duplicate email if changed
        if (request.getEmail() != null && !request.getEmail().equals(customer.getEmail())) {
            if (customerRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Customer with email " + request.getEmail() + " already exists");
            }
            customer.setEmail(request.getEmail());
        }
        
        // Update other fields if provided
        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null) {
            customer.setPhoneNumber(request.getPhoneNumber());
        }
        
        Customer updatedCustomer = customerRepository.save(customer);
        logger.info("Customer updated successfully with ID: {}", updatedCustomer.getId());
        
        return new CustomerDto(updatedCustomer);
    }
    
    /**
     * Delete customer
     */
    public void deleteCustomer(Long id) {
        logger.info("Deleting customer with ID: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
        
        // Delete associated addresses
        addressRepository.deleteAll(customer.getAddresses());
        
        customerRepository.delete(customer);
        logger.info("Customer deleted successfully with ID: {}", id);
    }
    
    /**
     * Get all customers with pagination
     */
    @Transactional(readOnly = true)
    public Page<CustomerDto> getAllCustomers(Pageable pageable) {
        logger.debug("Fetching all customers with pagination: {}", pageable);
        Page<Customer> customers = customerRepository.findAll(pageable);
        return customers.map(CustomerDto::new);
    }
    
    /**
     * Search customers
     */
    @Transactional(readOnly = true)
    public Page<CustomerDto> searchCustomers(String searchTerm, Pageable pageable) {
        logger.debug("Searching customers with term: {}", searchTerm);
        Page<Customer> customers = customerRepository.searchCustomers(searchTerm, pageable);
        return customers.map(CustomerDto::new);
    }
    
    /**
     * Get customers by status
     */
    @Transactional(readOnly = true)
    public Page<CustomerDto> getCustomersByStatus(Customer.CustomerStatus status, Pageable pageable) {
        logger.debug("Fetching customers with status: {}", status);
        Page<Customer> customers = customerRepository.findCustomersByStatus(status, pageable);
        return customers.map(CustomerDto::new);
    }
    
    /**
     * Get customer statistics
     */
    @Transactional(readOnly = true)
    public CustomerStatisticsDto getCustomerStatistics() {
        logger.debug("Generating customer statistics");
        
        long totalCustomers = customerRepository.count();
        long activeCustomers = customerRepository.countActiveCustomers();
        
        return new CustomerStatisticsDto(totalCustomers, activeCustomers);
    }
    
    /**
     * Check if customer exists by ID
     */
    @Transactional(readOnly = true)
    public boolean customerExists(Long id) {
        return customerRepository.existsById(id);
    }
    
    /**
     * Get active customers list
     */
    @Transactional(readOnly = true)
    public List<CustomerDto> getActiveCustomers() {
        logger.debug("Fetching all active customers");
        List<Customer> activeCustomers = customerRepository.findActiveCustomers();
        return activeCustomers.stream()
                .map(CustomerDto::new)
                .collect(Collectors.toList());
    }
}