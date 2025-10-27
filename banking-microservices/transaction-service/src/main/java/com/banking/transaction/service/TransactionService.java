package com.banking.transaction.service;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    
    @Autowired
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }
    
    public Transaction createTransaction(Long accountId, Transaction.TransactionType type,
                                       java.math.BigDecimal amount, java.math.BigDecimal balanceBefore,
                                       java.math.BigDecimal balanceAfter) {
        Transaction transaction = new Transaction(accountId, type, amount, balanceBefore, balanceAfter);
        transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        return transactionRepository.save(transaction);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByAccountId(accountId);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccountIdAndDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByAccountIdAndDateRange(accountId, startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccountIdAndStatus(Long accountId, Transaction.TransactionStatus status) {
        return transactionRepository.findByAccountIdAndStatus(accountId, status);
    }
}