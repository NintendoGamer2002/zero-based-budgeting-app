<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.budgetapp.model.*" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    Budget budget = user.getCurrentBudget();
    double unallocated = budget.getUnallocatedFunds();
    boolean balanced = budget.isZeroBasedBalanced();
%>
<!DOCTYPE html>
<html>
<head>
    <title>ZBB Dashboard - <%= user.getUsername() %></title>
    <style>
        body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; padding: 20px; color: #2c3e50; }
        .container { max-width: 1050px; margin: auto; }
        .header { display: flex; justify-content: space-between; align-items: center; background: #2c3e50; color: white; padding: 15px 25px; border-radius: 8px; }
        .summary-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; margin: 20px 0; }
        .stat-box { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.08); text-align: center; }
        .stat-value { font-size: 26px; font-weight: bold; margin-top: 8px; }
        .balanced { color: #27ae60; }
        .unbalanced { color: #e67e22; }
        .overbudget { color: #c0392b; }
        .forms-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; margin-bottom: 20px; }
        .card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.08); }
        h3 { margin-top: 0; border-bottom: 1px solid #eee; padding-bottom: 8px; }
        input, select { width: 100%; padding: 8px; margin: 6px 0 12px 0; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; }
        button { background: #2980b9; color: white; border: none; padding: 10px 15px; border-radius: 4px; cursor: pointer; font-weight: bold; }
        button:hover { background: #1f6391; }
        .logout-btn { background: #c0392b; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }
        th { background: #ecf0f1; }
        .alert-msg { background: #d4edda; color: #155724; padding: 12px; border-radius: 6px; margin-top: 15px; }
        .alert-err { background: #f8d7da; color: #721c24; padding: 12px; border-radius: 6px; margin-top: 15px; }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <div>
            <h2 style="margin:0;">Zero-Based Budget: <%= budget.getMonthYear() %></h2>
            <small>Logged in as: <strong><%= user.getUsername() %></strong> (Data auto-saved uniquely)</small>
        </div>
        <form action="budget" method="post" style="margin:0;">
            <input type="hidden" name="action" value="logout">
            <button type="submit" class="logout-btn">Switch User</button>
        </form>
    </div>

    <% if (request.getAttribute("message") != null) { %>
        <div class="alert-msg"><%= request.getAttribute("message") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert-err"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="summary-grid">
        <div class="stat-box">
            <div>Monthly Take-Home Income</div>
            <div class="stat-value">$<%= String.format("%.2f", budget.getMonthlyIncome()) %></div>
        </div>
        <div class="stat-box">
            <div>Total Allocated</div>
            <div class="stat-value">$<%= String.format("%.2f", budget.getTotalAllocated()) %></div>
        </div>
        <div class="stat-box">
            <div>Unallocated Funds (Target: $0.00)</div>
            <div class="stat-value <%= balanced ? "balanced" : (unallocated < 0 ? "overbudget" : "unbalanced") %>">
                $<%= String.format("%.2f", unallocated) %>
            </div>
            <small><%= balanced ? "Zero-Sum Balanced!" : (unallocated < 0 ? "Over-allocated!" : "Assign remaining dollars") %></small>
        </div>
    </div>

    <div class="forms-grid">
        <div class="card">
            <h3>1. Set Monthly Income</h3>
            <form action="budget" method="post">
                <input type="hidden" name="action" value="setIncome">
                <label>Take-Home Pay ($):</label>
                <input type="number" step="0.01" name="monthlyIncome" value="<%= budget.getMonthlyIncome() %>" required>
                <button type="submit">Update Income</button>
            </form>
        </div>

        <div class="card">
            <h3>2. Add Budget Category</h3>
            <form action="budget" method="post">
                <input type="hidden" name="action" value="addCategory">
                <label>Category Name:</label>
                <input type="text" name="categoryName" placeholder="e.g., Rent, Groceries, Emergency Fund" required>
                <label>Category Type:</label>
                <select name="categoryType">
                    <% for (CategoryType ct : CategoryType.values()) { %>
                        <option value="<%= ct.name() %>"><%= ct.getDisplayName() %></option>
                    <% } %>
                </select>
                <label>Allocated Amount ($):</label>
                <input type="number" step="0.01" name="allocatedAmount" required>
                <button type="submit">Add Category</button>
            </form>
        </div>

        <div class="card">
            <h3>3. Log an Expense</h3>
            <form action="budget" method="post">
                <input type="hidden" name="action" value="addExpense">
                <label>Category:</label>
                <select name="expenseCategory" required>
                    <% for (Category c : budget.getCategories()) { %>
                        <option value="<%= c.getName() %>"><%= c.getName() %> ($<%= String.format("%.2f", c.getRemainingBalance()) %> left)</option>
                    <% } %>
                </select>
                <label>Description:</label>
                <input type="text" name="description" placeholder="e.g., Electric Bill, Aldi" required>
                <label>Amount ($):</label>
                <input type="number" step="0.01" name="expenseAmount" required>
                <button type="submit">Record Expense</button>
            </form>
        </div>

        <div class="card">
            <h3>4. Reallocate Funds (Rule of Zero)</h3>
            <form action="budget" method="post">
                <input type="hidden" name="action" value="transfer">
                <label>Move From Category:</label>
                <select name="fromCategory" required>
                    <% for (Category c : budget.getCategories()) { %>
                        <option value="<%= c.getName() %>"><%= c.getName() %> ($<%= String.format("%.2f", c.getRemainingBalance()) %> available)</option>
                    <% } %>
                </select>
                <label>Move To Category:</label>
                <select name="toCategory" required>
                    <% for (Category c : budget.getCategories()) { %>
                        <option value="<%= c.getName() %>"><%= c.getName() %></option>
                    <% } %>
                </select>
                <label>Amount ($):</label>
                <input type="number" step="0.01" name="transferAmount" required>
                <button type="submit">Transfer Funds</button>
            </form>
        </div>
    </div>

    <div class="card" style="margin-bottom:20px;">
        <h3>Budget Categories</h3>
        <table>
            <tr>
                <th>Category</th>
                <th>Type</th>
                <th>Allocated</th>
                <th>Spent</th>
                <th>Remaining</th>
            </tr>
            <% for (Category c : budget.getCategories()) { %>
            <tr>
                <td><strong><%= c.getName() %></strong></td>
                <td><%= c.getType().getDisplayName() %></td>
                <td>$<%= String.format("%.2f", c.getAllocatedAmount()) %></td>
                <td>$<%= String.format("%.2f", c.getSpentAmount()) %></td>
                <td style="color:<%= c.getRemainingBalance() < 0 ? "#c0392b" : "#27ae60" %>; font-weight:bold;">
                    $<%= String.format("%.2f", c.getRemainingBalance()) %>
                </td>
            </tr>
            <% } %>
        </table>
    </div>

    <div class="card">
        <h3>Recent Transactions</h3>
        <ul>
            <% for (Transaction t : budget.getTransactions()) { %>
                <li><%= t.getSummary() %></li>
            <% } %>
        </ul>
    </div>
</div>
</body>
</html>
