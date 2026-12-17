package com.budgetapp.model;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private Budget currentBudget;

    public User(String username, Budget currentBudget) {
        this.username = username;
        this.currentBudget = currentBudget;
    }

    public String getUsername() {
        return username;
    }

    public Budget getCurrentBudget() {
        return currentBudget;
    }

    public void setCurrentBudget(Budget currentBudget) {
        this.currentBudget = currentBudget;
    }
}

