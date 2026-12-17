package com.budgetapp.model;

import java.io.Serializable;

public abstract class BudgetItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private double amount;

    public BudgetItem(String name, double amount) {
        this.name = name;
        this.amount = amount;
    }

    // Abstract method enforced across subclasses
    public abstract String getSummary();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}

