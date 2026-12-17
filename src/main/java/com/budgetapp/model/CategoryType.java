package com.budgetapp.model;

public enum CategoryType {
    FIXED_EXPENSE("Fixed Expense"),
    VARIABLE_NECESSITY("Variable Necessity"),
    DISCRETIONARY("Discretionary"),
    SAVINGS("Savings"),
    DEBT_PAYMENT("Debt Payment");

    private final String displayName;

    CategoryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

