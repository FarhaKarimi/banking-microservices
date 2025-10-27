package com.banking.account.repository;

import com.banking.account.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByAccountNumber(String accountNumber);
    
    List<Account> findByCustomerId(Long customerId);
    
    boolean existsByAccountNumber(String accountNumber);
    
    boolean existsByCustomerId(Long customerId);
    
    @Query("SELECT a FROM Account a WHERE a.customerId = :customerId AND a.status = 'ACTIVE'")
    List<Account> findActiveAccountsByCustomerId(@Param("customerId") Long customerId);
    
    @Query("SELECT a FROM Account a WHERE a.balance >= :amount")
    List<Account> findAccountsWithBalanceAtLeast(@Param("amount") BigDecimal amount);
    
    @Query("SELECT a FROM Account a WHERE a.status = :status ORDER BY a.createdAt DESC")
    Page<Account> findAccountsByStatus(@Param("status") Account.AccountStatus status, Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM Account a WHERE a.customerId = :customerId AND a.status = 'ACTIVE'")
    long countActiveAccountsByCustomer(@Param("customerId") Long customerId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Account a SET a.balance = a.balance + :amount WHERE a.id = :accountId")
    void creditAccount(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);
    
    @Modifying
    @Transactional
    @Query("UPDATE Account a SET a.balance = a.balance - :amount WHERE a.id = :accountId")
    void debitAccount(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);
}