package com.budgetapp.service;

import com.budgetapp.model.Budget;
import com.budgetapp.model.Category;
import com.budgetapp.model.Transaction;
import com.budgetapp.model.User;

import java.io.*;
import java.time.YearMonth;

public class BudgetService {
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + "zbb_user_data";

    public BudgetService() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // Loads an existing user's saved data or creates a fresh budget for a new username
    public User loadOrCreateUser(String username) {
        String cleanName = sanitizeUsername(username);
        File userFile = new File(DATA_DIR, cleanName + ".dat");

        if (userFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(userFile))) {
                return (User) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        // Create default budget for new user
        Budget defaultBudget = new Budget(YearMonth.now().toString(), 0.0);
        User newUser = new User(username.trim(), defaultBudget);
        saveUser(newUser);
        return newUser;
    }

    // Saves each user's data to their own unique file
    public void saveUser(User user) {
        if (user == null || user.getUsername() == null) return;
        String cleanName = sanitizeUsername(user.getUsername());
        File userFile = new File(DATA_DIR, cleanName + ".dat");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(userFile))) {
            oos.writeObject(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean recordExpense(Budget budget, String categoryName, String description, double amount) {
        if (amount <= 0) return false;
        Category category = findCategory(budget, categoryName);
        if (category == null) return false;

        category.addExpense(amount);
        budget.addTransaction(new Transaction(description, amount, category.getName()));
        return true;
    }

    // Moves money between categories when unexpected expenses happen
    public boolean transferFunds(Budget budget, String fromCategoryName, String toCategoryName, double amount) {
        if (amount <= 0) {
            return false;
        }

        Category source = findCategory(budget, fromCategoryName);
        Category destination = findCategory(budget, toCategoryName);

        if (source == null || destination == null) {
            return false;
        }

        if (source.getRemainingBalance() < amount) {
            return false;
        }

        source.setAllocatedAmount(source.getAllocatedAmount() - amount);
        destination.setAllocatedAmount(destination.getAllocatedAmount() + amount);
        return true;
    }

    public Category findCategory(Budget budget, String name) {
        for (Category category : budget.getCategories()) {
            if (category.getName().equalsIgnoreCase(name)) {
                return category;
            }
        }
        return null;
    }

    private String sanitizeUsername(String username) {
        return username.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "_");
    }
}
