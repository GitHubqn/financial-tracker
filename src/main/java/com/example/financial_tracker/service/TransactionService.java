package com.example.financial_tracker.service;

import com.example.financial_tracker.model.Transaction;
import com.example.financial_tracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    // CRUD операции

    // Создать транзакцию
    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    // Получить все транзакции
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Получить транзакцию по ID
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    // Обновить транзакцию
    public Transaction updateTransaction(Long id, Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Транзакция не найдена с id: " + id));

        transaction.setDescription(transactionDetails.getDescription());
        transaction.setAmount(transactionDetails.getAmount());
        transaction.setCategory(transactionDetails.getCategory());
        transaction.setDate(transactionDetails.getDate());
        transaction.setType(transactionDetails.getType());

        return transactionRepository.save(transaction);
    }

    // Удалить транзакцию
    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Транзакция не найдена с id: " + id));

        transactionRepository.delete(transaction);
    }

    // Бизнес-логика

    // Получить баланс
    public BigDecimal getBalance() {
        List<Transaction> transactions = transactionRepository.findAll();
        BigDecimal balance = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if ("ДОХОД".equals(transaction.getType())) {
                balance = balance.add(transaction.getAmount());
            } else {
                balance = balance.subtract(transaction.getAmount());
            }
        }

        return balance;
    }

    // Получить общий доход
    public BigDecimal getTotalIncome() {
        List<Transaction> incomes = transactionRepository.findByType("ДОХОД");
        return incomes.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Получить общий расход
    public BigDecimal getTotalExpense() {
        List<Transaction> expenses = transactionRepository.findByType("РАСХОД");
        return expenses.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Получить транзакции за период
    public List<Transaction> getTransactionsByPeriod(LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByDateBetween(startDate, endDate);
    }
}