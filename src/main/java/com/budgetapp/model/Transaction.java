package com.budgetapp.model;

import java.time.LocalDate;

public class Transaction extends BudgetItem {
    private static final long serialVersionUID = 1L;
    private String categoryName;
    private String date;

    public Transaction(String description, double amount, String categoryName) {
        super(description, amount);
        this.categoryName = categoryName;
        this.date = LocalDate.now().toString();
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDate() {
        return date;
    }

    @Override
    public String getSummary() {
        return String.format("[%s] %s (-$%.2f) under %s", date, getName(), getAmount(), categoryName);
    }
}

