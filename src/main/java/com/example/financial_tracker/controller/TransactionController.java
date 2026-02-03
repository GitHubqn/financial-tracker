package com.example.financial_tracker.controller;

import com.example.financial_tracker.model.Transaction;
import com.example.financial_tracker.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;  // Изменено с javax.validation на jakarta.validation
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // Главная страница со списком транзакций
    @GetMapping
    public String showTransactions(Model model) {
        List<Transaction> transactions = transactionService.getAllTransactions();
        BigDecimal balance = transactionService.getBalance();
        BigDecimal totalIncome = transactionService.getTotalIncome();
        BigDecimal totalExpense = transactionService.getTotalExpense();

        model.addAttribute("transactions", transactions);
        model.addAttribute("balance", balance);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);

        return "index";
    }

    // Форма добавления новой транзакции
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("transaction", new Transaction());
        model.addAttribute("today", LocalDate.now());
        return "add-transaction";
    }

    // Обработка добавления транзакции
    @PostMapping("/add")
    public String addTransaction(@Valid @ModelAttribute("transaction") Transaction transaction,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("today", LocalDate.now());
            return "add-transaction";
        }

        transactionService.createTransaction(transaction);
        return "redirect:/transactions";
    }

    // Форма редактирования транзакции
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Transaction transaction = transactionService.getTransactionById(id)
                .orElseThrow(() -> new RuntimeException("Транзакция не найдена с id: " + id));

        model.addAttribute("transaction", transaction);
        return "edit-transaction";
    }

    // Обработка обновления транзакции
    @PostMapping("/update/{id}")
    public String updateTransaction(@PathVariable("id") Long id,
                                    @Valid @ModelAttribute("transaction") Transaction transaction,
                                    BindingResult result) {
        if (result.hasErrors()) {
            return "edit-transaction";
        }

        transactionService.updateTransaction(id, transaction);
        return "redirect:/transactions";
    }

    // Удаление транзакции
    @GetMapping("/delete/{id}")
    public String deleteTransaction(@PathVariable("id") Long id) {
        transactionService.deleteTransaction(id);
        return "redirect:/transactions";
    }

    // Фильтрация по типу
    @GetMapping("/type/{type}")
    public String filterByType(@PathVariable("type") String type, Model model) {
        List<Transaction> transactions = transactionService.getAllTransactions()
                .stream()
                .filter(t -> t.getType().equals(type))
                .toList();  // Метод toList() доступен в Java 16+

        BigDecimal filteredBalance = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if ("ДОХОД".equals(transaction.getType())) {
                filteredBalance = filteredBalance.add(transaction.getAmount());
            } else {
                filteredBalance = filteredBalance.subtract(transaction.getAmount());
            }
        }

        model.addAttribute("transactions", transactions);
        model.addAttribute("balance", filteredBalance);
        model.addAttribute("filterType", type);

        return "index";
    }
}