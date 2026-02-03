package com.example.financial_tracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Описание не может быть пустым")
    @Size(min = 2, max = 100, message = "Описание должно быть от 2 до 100 символов")
    @Column(nullable = false)
    private String description;

    @NotNull(message = "Сумма не может быть пустой")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше 0")
    @DecimalMax(value = "1000000", message = "Сумма не может превышать 1,000,000")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotBlank(message = "Категория не может быть пустой")
    @Column(nullable = false)
    private String category;

    @NotNull(message = "Дата не может быть пустой")
    @PastOrPresent(message = "Дата не может быть в будущем")
    @Column(nullable = false)
    private LocalDate date;

    @NotBlank(message = "Тип операции не может быть пустым")
    @Pattern(regexp = "^(ДОХОД|РАСХОД)$", message = "Тип операции должен быть ДОХОД или РАСХОД")
    @Column(nullable = false)
    private String type;

    // Конструкторы
    public Transaction() {}

    public Transaction(String description, BigDecimal amount, String category, LocalDate date, String type) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.type = type;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}