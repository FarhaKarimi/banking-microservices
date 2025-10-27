package com.banking.customer.repository;

import com.banking.customer.entity.Address;
import com.banking.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    
    List<Address> findByCustomer(Customer customer);
    
    List<Address> findByCustomerAndAddressType(Customer customer, Address.AddressType addressType);
    
    @Query("SELECT a FROM Address a WHERE a.customer = :customer AND a.isPrimary = true")
    Address findPrimaryAddressByCustomer(@Param("customer") Customer customer);
    
    @Modifying
    @Transactional
    @Query("UPDATE Address a SET a.isPrimary = false WHERE a.customer = :customer")
    void removePrimaryFlag(@Param("customer") Customer customer);
    
    boolean existsByCustomerAndIsPrimaryTrue(Customer customer);
}