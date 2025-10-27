package com.banking.account.controller;

import com.banking.account.entity.Account;
import com.banking.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Account Management", description = "API for managing bank accounts")
@CrossOrigin(origins = "*")
public class AccountController {
    
    private final AccountService accountService;
    
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    @PostMapping
    @Operation(summary = "Create a new account", description = "Creates a new bank account for a customer")
    public ResponseEntity<Account> createAccount(
            @RequestParam String accountNumber,
            @RequestParam Long customerId,
            @RequestParam(defaultValue = "CHECKING") Account.AccountType accountType) {
        
        Account account = accountService.createAccount(accountNumber, customerId, accountType);
        return new ResponseEntity<>(account, HttpStatus.CREATED);
    }
    
    @GetMapping("/{accountId}")
    @Operation(summary = "Get account by ID", description = "Retrieves account information by account ID")
    public ResponseEntity<Account> getAccountById(
            @Parameter(description = "Account ID", required = true) @PathVariable Long accountId) {
        
        Account account = accountService.getAccountById(accountId);
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get account by account number", description = "Retrieves account information by account number")
    public ResponseEntity<Account> getAccountByAccountNumber(
            @Parameter(description = "Account number", required = true) @PathVariable String accountNumber) {
        
        Account account = accountService.getAccountByAccountNumber(accountNumber);
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get accounts by customer ID", description = "Retrieves all accounts for a customer")
    public ResponseEntity<List<Account>> getAccountsByCustomerId(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long customerId) {
        
        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(accounts);
    }
    
    @GetMapping("/customer/{customerId}/active")
    @Operation(summary = "Get active accounts by customer ID", description = "Retrieves all active accounts for a customer")
    public ResponseEntity<List<Account>> getActiveAccountsByCustomerId(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long customerId) {
        
        List<Account> accounts = accountService.getActiveAccountsByCustomerId(customerId);
        return ResponseEntity.ok(accounts);
    }
    
    @PostMapping("/{accountId}/credit")
    @Operation(summary = "Credit account", description = "Adds money to an account")
    public ResponseEntity<Void> creditAccount(
            @Parameter(description = "Account ID", required = true) @PathVariable Long accountId,
            @RequestParam BigDecimal amount) {
        
        accountService.creditAccount(accountId, amount);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{accountId}/debit")
    @Operation(summary = "Debit account", description = "Removes money from an account")
    public ResponseEntity<Void> debitAccount(
            @Parameter(description = "Account ID", required = true) @PathVariable Long accountId,
            @RequestParam BigDecimal amount) {
        
        accountService.debitAccount(accountId, amount);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/transfer")
    @Operation(summary = "Transfer money", description = "Transfers money between two accounts")
    public ResponseEntity<Void> transferMoney(
            @RequestParam String fromAccountNumber,
            @RequestParam String toAccountNumber,
            @RequestParam BigDecimal amount) {
        
        accountService.transferMoney(fromAccountNumber, toAccountNumber, amount);
        return ResponseEntity.ok().build();
    }
    
    @PatchMapping("/{accountId}/status")
    @Operation(summary = "Update account status", description = "Updates the status of an account")
    public ResponseEntity<Account> updateAccountStatus(
            @Parameter(description = "Account ID", required = true) @PathVariable Long accountId,
            @RequestParam Account.AccountStatus status) {
        
        Account account = accountService.updateAccountStatus(accountId, status);
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/{accountId}/exists")
    @Operation(summary = "Check if account exists", description = "Checks if an account exists by ID")
    public ResponseEntity<java.util.Map<String, Boolean>> accountExists(
            @Parameter(description = "Account ID", required = true) @PathVariable Long accountId) {
        
        boolean exists = accountService.accountExists(accountId);
        java.util.Map<String, Boolean> response = new java.util.HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }
}