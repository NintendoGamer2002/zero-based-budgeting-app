package com.budgetapp.model;

public class Category extends BudgetItem {
    private static final long serialVersionUID = 1L;
    private CategoryType type;
    private double spentAmount;

    public Category(String name, double allocatedAmount) {
        this(name, allocatedAmount, CategoryType.VARIABLE_NECESSITY);
    }

    public Category(String name, double allocatedAmount, CategoryType type) {
        super(name, allocatedAmount);
        this.type = type;
        this.spentAmount = 0.0;
    }

    public void addExpense(double amount) {
        if (amount > 0) {
            this.spentAmount += amount;
        }
    }

    public double getRemainingBalance() {
        return getAmount() - spentAmount;
    }

    public double getAllocatedAmount() {
        return getAmount();
    }

    public void setAllocatedAmount(double allocatedAmount) {
        setAmount(allocatedAmount);
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }

    @Override
    public String getSummary() {
        return String.format("%s (%s): $%.2f allocated, $%.2f remaining",
                getName(), type.getDisplayName(), getAllocatedAmount(), getRemainingBalance());
    }
}

