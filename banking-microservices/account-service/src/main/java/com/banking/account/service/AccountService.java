package com.banking.account.service;

import com.banking.account.entity.Account;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.DuplicateAccountException;
import com.banking.account.exception.InsufficientBalanceException;
import com.banking.account.exception.InvalidCustomerException;
import com.banking.account.repository.AccountRepository;
import com.banking.account.client.CustomerServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AccountService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    
    private final AccountRepository accountRepository;
    private final CustomerServiceClient customerServiceClient;
    
    @Autowired
    public AccountService(AccountRepository accountRepository, CustomerServiceClient customerServiceClient) {
        this.accountRepository = accountRepository;
        this.customerServiceClient = customerServiceClient;
    }
    
    public Account createAccount(String accountNumber, Long customerId, Account.AccountType accountType) {
        logger.info("Creating account for customer {} with account number {}", customerId, accountNumber);
        
        // Check if account number already exists
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new DuplicateAccountException("Account number " + accountNumber + " already exists");
        }
        
        // Verify customer exists
        ResponseEntity<Map<String, Boolean>> response = customerServiceClient.customerExists(customerId);
        if (!response.getBody().get("exists")) {
            throw new InvalidCustomerException("Customer with ID " + customerId + " does not exist");
        }
        
        // Check if customer already has an active account of the same type
        long activeAccountCount = accountRepository.countActiveAccountsByCustomer(customerId);
        if (activeAccountCount > 0) {
            throw new DuplicateAccountException("Customer already has an active account");
        }
        
        Account account = new Account(accountNumber, customerId, accountType);
        Account savedAccount = accountRepository.save(account);
        
        logger.info("Account created successfully with ID: {}", savedAccount.getId());
        return savedAccount;
    }
    
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + id));
    }
    
    public Account getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
    }
    
    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }
    
    public List<Account> getActiveAccountsByCustomerId(Long customerId) {
        return accountRepository.findActiveAccountsByCustomerId(customerId);
    }
    
    public void creditAccount(Long accountId, BigDecimal amount) {
        logger.info("Crediting {} to account {}", amount, accountId);
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        
        accountRepository.creditAccount(accountId, amount);
        logger.info("Account {} credited successfully", accountId);
    }
    
    public void debitAccount(Long accountId, BigDecimal amount) {
        logger.info("Debiting {} from account {}", amount, accountId);
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        
        Account account = getAccountById(accountId);
        
        if (!account.canDebit(amount)) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + 
                    account.getBalance() + ", Required: " + amount);
        }
        
        accountRepository.debitAccount(accountId, amount);
        logger.info("Account {} debited successfully", accountId);
    }
    
    public void transferMoney(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        logger.info("Transferring {} from {} to {}", amount, fromAccountNumber, toAccountNumber);
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        
        Account fromAccount = getAccountByAccountNumber(fromAccountNumber);
        Account toAccount = getAccountByAccountNumber(toAccountNumber);
        
        // Check if from account has sufficient balance
        if (!fromAccount.canDebit(amount)) {
            throw new InsufficientBalanceException("Insufficient balance in source account");
        }
        
        // Perform transfer
        debitAccount(fromAccount.getId(), amount);
        creditAccount(toAccount.getId(), amount);
        
        logger.info("Transfer completed successfully");
    }
    
    public Account updateAccountStatus(Long accountId, Account.AccountStatus status) {
        logger.info("Updating account {} status to {}", accountId, status);
        
        Account account = getAccountById(accountId);
        account.setStatus(status);
        
        Account updatedAccount = accountRepository.save(account);
        logger.info("Account status updated successfully");
        
        return updatedAccount;
    }
    
    public boolean accountExists(Long accountId) {
        return accountRepository.existsById(accountId);
    }
    
    public boolean accountExists(String accountNumber) {
        return accountRepository.existsByAccountNumber(accountNumber);
    }
    
    public long getAccountBalance(Long accountId) {
        Account account = getAccountById(accountId);
        return account.getBalance().longValue();
    }
}