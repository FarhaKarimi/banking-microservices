package com.banking.customer.repository;

import com.banking.customer.entity.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer("Ali", "Ahmadi", "1234567890", "ali.ahmadi@example.com", "+98 912 345 6789");
    }

    @Test
    void save_ShouldSaveCustomerSuccessfully() {
        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertNotNull(savedCustomer.getId());
        assertEquals("Ali", savedCustomer.getFirstName());
        assertEquals("Ahmadi", savedCustomer.getLastName());
        assertEquals("1234567890", savedCustomer.getNationalId());
        assertEquals("ali.ahmadi@example.com", savedCustomer.getEmail());
        assertNotNull(savedCustomer.getCreatedAt());
        assertNotNull(savedCustomer.getUpdatedAt());
    }

    @Test
    void findByNationalId_WithExistingNationalId_ShouldReturnCustomer() {
        // Given
        Customer savedCustomer = customerRepository.save(customer);

        // When
        Optional<Customer> found = customerRepository.findByNationalId("1234567890");

        // Then
        assertTrue(found.isPresent());
        assertEquals(savedCustomer.getId(), found.get().getId());
        assertEquals("Ali", found.get().getFirstName());
    }

    @Test
    void findByNationalId_WithNonExistingNationalId_ShouldReturnEmpty() {
        // When
        Optional<Customer> found = customerRepository.findByNationalId("9999999999");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void findByEmail_WithExistingEmail_ShouldReturnCustomer() {
        // Given
        Customer savedCustomer = customerRepository.save(customer);

        // When
        Optional<Customer> found = customerRepository.findByEmail("ali.ahmadi@example.com");

        // Then
        assertTrue(found.isPresent());
        assertEquals(savedCustomer.getId(), found.get().getId());
    }

    @Test
    void findByEmail_WithNonExistingEmail_ShouldReturnEmpty() {
        // When
        Optional<Customer> found = customerRepository.findByEmail("nonexistent@example.com");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void existsByNationalId_WithExistingNationalId_ShouldReturnTrue() {
        // Given
        customerRepository.save(customer);

        // When
        boolean exists = customerRepository.existsByNationalId("1234567890");

        // Then
        assertTrue(exists);
    }

    @Test
    void existsByNationalId_WithNonExistingNationalId_ShouldReturnFalse() {
        // When
        boolean exists = customerRepository.existsByNationalId("9999999999");

        // Then
        assertFalse(exists);
    }

    @Test
    void existsByEmail_WithExistingEmail_ShouldReturnTrue() {
        // Given
        customerRepository.save(customer);

        // When
        boolean exists = customerRepository.existsByEmail("ali.ahmadi@example.com");

        // Then
        assertTrue(exists);
    }

    @Test
    void existsByEmail_WithNonExistingEmail_ShouldReturnFalse() {
        // When
        boolean exists = customerRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertFalse(exists);
    }

    @Test
    void countActiveCustomers_WithActiveCustomers_ShouldReturnCorrectCount() {
        // Given
        customerRepository.save(customer);
        
        // Save another active customer
        Customer anotherCustomer = new Customer("Sara", "Rezaei", "0987654321", 
                                              "sara.rezaei@example.com", "+98 913 456 7890");
        customerRepository.save(anotherCustomer);

        // When
        long count = customerRepository.countActiveCustomers();

        // Then
        assertEquals(2, count);
    }

    @Test
    void findActiveCustomers_ShouldReturnOnlyActiveCustomers() {
        // Given
        Customer activeCustomer1 = customerRepository.save(customer);
        Customer activeCustomer2 = new Customer("Sara", "Rezaei", "0987654321", 
                                              "sara.rezaei@example.com", "+98 913 456 7890");
        customerRepository.save(activeCustomer2);
        
        // Create inactive customer
        Customer inactiveCustomer = new Customer("Mohammad", "Karimi", "1111111111", 
                                               "mohammad.karimi@example.com", "+98 914 567 8901");
        inactiveCustomer.setStatus(Customer.CustomerStatus.INACTIVE);
        customerRepository.save(inactiveCustomer);

        // When
        var activeCustomers = customerRepository.findActiveCustomers();

        // Then
        assertEquals(2, activeCustomers.size());
        assertTrue(activeCustomers.stream().anyMatch(c -> c.getId().equals(activeCustomer1.getId())));
        assertTrue(activeCustomers.stream().anyMatch(c -> c.getId().equals(activeCustomer2.getId())));
        assertFalse(activeCustomers.stream().anyMatch(c -> c.getId().equals(inactiveCustomer.getId())));
    }
}