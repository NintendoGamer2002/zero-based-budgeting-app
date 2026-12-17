package com.budgetapp.controller;

import com.budgetapp.model.Budget;
import com.budgetapp.model.Category;
import com.budgetapp.model.CategoryType;
import com.budgetapp.model.User;
import com.budgetapp.service.BudgetService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/budget")
public class BudgetServlet extends HttpServlet {
    private final BudgetService budgetService = new BudgetService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            resp.sendRedirect("index.jsp");
            return;
        }
        req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        if ("login".equals(action)) {
            String username = req.getParameter("username");
            if (username != null && !username.trim().isEmpty()) {
                User user = budgetService.loadOrCreateUser(username);
                session.setAttribute("user", user);
                resp.sendRedirect("dashboard.jsp");
            } else {
                resp.sendRedirect("index.jsp?error=Please+enter+a+username");
            }
            return;
        }

        if ("logout".equals(action)) {
            session.invalidate();
            resp.sendRedirect("index.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect("index.jsp");
            return;
        }

        Budget budget = user.getCurrentBudget();
        String message = "";
        String error = "";

        try {
            switch (action) {
                case "setIncome":
                    double income = Double.parseDouble(req.getParameter("monthlyIncome"));
                    if (income >= 0) {
                        budget.setMonthlyIncome(income);
                        message = "Monthly income updated!";
                    } else {
                        error = "Income cannot be negative.";
                    }
                    break;

                case "addCategory":
                    String catName = req.getParameter("categoryName");
                    double allocated = Double.parseDouble(req.getParameter("allocatedAmount"));
                    CategoryType type = CategoryType.valueOf(req.getParameter("categoryType"));

                    if (catName != null && !catName.trim().isEmpty() && allocated >= 0) {
                        budget.addCategory(new Category(catName.trim(), allocated, type));
                        message = "Category '" + catName.trim() + "' added!";
                    } else {
                        error = "Invalid category name or amount.";
                    }
                    break;

                case "addExpense":
                    String expCategory = req.getParameter("expenseCategory");
                    String description = req.getParameter("description");
                    double expAmount = Double.parseDouble(req.getParameter("expenseAmount"));

                    if (budgetService.recordExpense(budget, expCategory, description, expAmount)) {
                        message = "Expense recorded!";
                    } else {
                        error = "Could not record expense. Check category and amount.";
                    }
                    break;

                case "transfer":
                    String fromCat = req.getParameter("fromCategory");
                    String toCat = req.getParameter("toCategory");
                    double transferAmt = Double.parseDouble(req.getParameter("transferAmount"));

                    if (budgetService.transferFunds(budget, fromCat, toCat, transferAmt)) {
                        message = String.format("Transferred $%.2f from %s to %s!", transferAmt, fromCat, toCat);
                    } else {
                        error = "Transfer failed: verify source category has enough remaining balance.";
                    }
                    break;
            }
        } catch (NumberFormatException e) {
            error = "Please enter a valid numeric dollar amount.";
        }

        // Persist updated user data uniquely to disk
        budgetService.saveUser(user);

        if (!message.isEmpty()) req.setAttribute("message", message);
        if (!error.isEmpty()) req.setAttribute("error", error);

        req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
    }
}

