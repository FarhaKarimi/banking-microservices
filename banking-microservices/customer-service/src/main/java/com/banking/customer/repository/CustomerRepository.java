package com.banking.customer.repository;

import com.banking.customer.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByNationalId(String nationalId);
    
    Optional<Customer> findByEmail(String email);
    
    boolean existsByNationalId(String nationalId);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT c FROM Customer c WHERE c.status = 'ACTIVE' ORDER BY c.createdAt DESC")
    List<Customer> findActiveCustomers();
    
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "c.nationalId LIKE CONCAT('%', :searchTerm, '%')")
    Page<Customer> searchCustomers(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT c FROM Customer c WHERE c.status = :status ORDER BY c.createdAt DESC")
    Page<Customer> findCustomersByStatus(@Param("status") Customer.CustomerStatus status, Pageable pageable);
    
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.status = 'ACTIVE'")
    long countActiveCustomers();
    
    @Query("SELECT c FROM Customer c ORDER BY c.createdAt DESC")
    Page<Customer> findAllOrderedByCreatedAt(Pageable pageable);
}