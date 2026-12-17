package com.budgetapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;
    private String monthYear;
    private double monthlyIncome;
    private List<Category> categories;
    private List<Transaction> transactions;

    public Budget(String monthYear, double monthlyIncome) {
        this.monthYear = monthYear;
        this.monthlyIncome = monthlyIncome;
        this.categories = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    public void addCategory(Category category) {
        categories.add(category);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public double getTotalAllocated() {
        double total = 0.0;
        for (Category category : categories) {
            total += category.getAllocatedAmount();
        }
        return total;
    }

    // Core Zero-Based Budgeting rule: this must reach 0.00
    public double getUnallocatedFunds() {
        return monthlyIncome - getTotalAllocated();
    }

    public boolean isZeroBasedBalanced() {
        return Math.abs(getUnallocatedFunds()) < 0.01;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
}

