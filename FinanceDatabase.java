package com.financetracker;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceDatabase {
    private Connection connection;

    public FinanceDatabase() {
        connect();
        initializeDatabase();
    }

    private void connect() {
        try {
            String url = "jdbc:mysql://localhost:3306/personal_finance?createDatabaseIfNotExist=true&useSSL=false";
            String user = "root";
            String password = "Shivank123";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to Personal Finance Database");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.out.println("Using in-memory H2 database for development");
            setupFallbackDatabase();
        }
    }

    private void setupFallbackDatabase() {
        try {
            String url = "jdbc:h2:mem:personal_finance;DB_CLOSE_DELAY=-1";
            connection = DriverManager.getConnection(url, "sa", "");
            System.out.println("Connected to H2 in-memory database");
        } catch (SQLException e) {
            System.err.println("Fallback database failed: " + e.getMessage());
        }
    }

    private void initializeDatabase() {
        // Categories table for better organization
        String createCategories = """
            CREATE TABLE IF NOT EXISTS categories (
                category_id INTEGER PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(50) NOT NULL UNIQUE,
                type VARCHAR(20) NOT NULL,
                color VARCHAR(20)
            )
        """;

        // Budgets table for financial planning
        String createBudgets = """
            CREATE TABLE IF NOT EXISTS budgets (
                budget_id INTEGER PRIMARY KEY AUTO_INCREMENT,
                category_id INTEGER,
                month_year VARCHAR(7) NOT NULL,
                budget_amount DECIMAL(10,2) NOT NULL,
                FOREIGN KEY (category_id) REFERENCES categories(category_id)
            )
        """;

        // Transactions table (updated with foreign key)
        String createTransactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id INTEGER PRIMARY KEY AUTO_INCREMENT,
                date DATE NOT NULL,
                description VARCHAR(200) NOT NULL,
                category_id INTEGER,
                amount DECIMAL(10,2) NOT NULL,
                type VARCHAR(20),
                payment_method VARCHAR(50),
                notes TEXT,
                FOREIGN KEY (category_id) REFERENCES categories(category_id)
            )
        """;

        // Financial goals table
        String createGoals = """
            CREATE TABLE IF NOT EXISTS financial_goals (
                goal_id INTEGER PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL,
                target_amount DECIMAL(10,2) NOT NULL,
                current_amount DECIMAL(10,2) DEFAULT 0,
                deadline DATE,
                completed BOOLEAN DEFAULT FALSE
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createCategories);
            stmt.execute(createBudgets);
            stmt.execute(createTransactions);
            stmt.execute(createGoals);
            System.out.println("Database initialized successfully");

            // Insert default categories only if table is empty
            insertDefaultCategories();
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    private void insertDefaultCategories() {
        String checkSql = "SELECT COUNT(*) as count FROM categories";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt("count") == 0) {
                String[] expenseCategories = {
                        "Food & Dining", "Transportation", "Shopping", "Entertainment",
                        "Healthcare", "Education", "Housing", "Utilities", "Insurance", "Other"
                };
                String[] incomeCategories = {
                        "Salary", "Freelance", "Investment", "Gift", "Bonus", "Other Income"
                };

                String insertSql = "INSERT INTO categories (name, type, color) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertSql)) {
                    for (String category : expenseCategories) {
                        pstmt.setString(1, category);
                        pstmt.setString(2, "Expense");
                        pstmt.setString(3, getRandomColor());
                        pstmt.addBatch();
                    }
                    for (String category : incomeCategories) {
                        pstmt.setString(1, category);
                        pstmt.setString(2, "Income");
                        pstmt.setString(3, getRandomColor());
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                    System.out.println("Default categories added");
                }
            }
        } catch (SQLException e) {
            System.err.println("Insert default categories failed: " + e.getMessage());
        }
    }

    private String getRandomColor() {
        String[] colors = {"#FF6B6B", "#4ECDC4", "#FFD166", "#06D6A0", "#118AB2", "#EF476F", "#073B4C"};
        return colors[(int) (Math.random() * colors.length)];
    }

    // Get all categories for a type
    public List<String> getCategories(String type) {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT name FROM categories WHERE type=? ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("Get categories failed: " + e.getMessage());
        }
        return categories;
    }

    // Get category ID by name
    public Integer getCategoryId(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT category_id FROM categories WHERE name=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, categoryName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("category_id");
            }
        } catch (SQLException e) {
            System.err.println("Get category ID failed: " + e.getMessage());
        }
        return null;
    }

    // Add transaction with category name (converts to ID)
    public boolean addTransaction(LocalDate date, String description, String categoryName,
                                  double amount, String type, String paymentMethod, String notes) {
        Integer categoryId = getCategoryId(categoryName);
        String sql = "INSERT INTO transactions (date, description, category_id, amount, type, payment_method, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            pstmt.setString(2, description);
            pstmt.setObject(3, categoryId);
            pstmt.setDouble(4, amount);
            pstmt.setString(5, type);
            pstmt.setString(6, paymentMethod);
            pstmt.setString(7, notes);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Add transaction failed: " + e.getMessage());
            return false;
        }
    }

    // Get transactions with JOIN for category name
    public List<String[]> getTransactions(String filter, String typeFilter) {
        List<String[]> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT t.*, c.name as category_name 
            FROM transactions t 
            LEFT JOIN categories c ON t.category_id = c.category_id 
            WHERE 1=1
        """);

        if (filter != null && !filter.isEmpty()) {
            sql.append(" AND (t.description LIKE ? OR c.name LIKE ?)");
        }
        if (typeFilter != null && !typeFilter.equals("All")) {
            sql.append(" AND t.type = ?");
        }
        sql.append(" ORDER BY t.date DESC");

        try (PreparedStatement pstmt = connection.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (filter != null && !filter.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + filter + "%");
                pstmt.setString(paramIndex++, "%" + filter + "%");
            }
            if (typeFilter != null && !typeFilter.equals("All")) {
                pstmt.setString(paramIndex, typeFilter);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String[] transaction = new String[9];
                transaction[0] = String.valueOf(rs.getInt("transaction_id"));
                transaction[1] = rs.getDate("date").toString();
                transaction[2] = rs.getString("description");
                transaction[3] = rs.getString("category_name") != null ? rs.getString("category_name") : "Uncategorized";
                transaction[4] = String.format("$%.2f", rs.getDouble("amount"));
                transaction[5] = rs.getString("type");
                transaction[6] = rs.getString("payment_method") != null ? rs.getString("payment_method") : "";
                transaction[7] = rs.getString("notes") != null ? rs.getString("notes") : "";
                transaction[8] = rs.getString("category_name"); // For color mapping

                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Get transactions failed: " + e.getMessage());
        }
        return transactions;
    }

    // Get single transaction with category name
    public String[] getTransactionById(int id) {
        String sql = """
            SELECT t.*, c.name as category_name 
            FROM transactions t 
            LEFT JOIN categories c ON t.category_id = c.category_id 
            WHERE t.transaction_id=?
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String[] transaction = new String[9];
                transaction[0] = String.valueOf(rs.getInt("transaction_id"));
                transaction[1] = rs.getDate("date").toString();
                transaction[2] = rs.getString("description");
                transaction[3] = rs.getString("category_name") != null ? rs.getString("category_name") : "";
                transaction[4] = String.valueOf(rs.getDouble("amount"));
                transaction[5] = rs.getString("type");
                transaction[6] = rs.getString("payment_method") != null ? rs.getString("payment_method") : "";
                transaction[7] = rs.getString("notes") != null ? rs.getString("notes") : "";
                transaction[8] = rs.getString("category_name");
                return transaction;
            }
        } catch (SQLException e) {
            System.err.println("Get transaction by ID failed: " + e.getMessage());
        }
        return null;
    }

    // Update transaction with category name
    public boolean updateTransaction(int id, LocalDate date, String description, String categoryName,
                                     double amount, String type, String paymentMethod, String notes) {
        Integer categoryId = getCategoryId(categoryName);
        String sql = "UPDATE transactions SET date=?, description=?, category_id=?, amount=?, type=?, payment_method=?, notes=? WHERE transaction_id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            pstmt.setString(2, description);
            pstmt.setObject(3, categoryId);
            pstmt.setDouble(4, amount);
            pstmt.setString(5, type);
            pstmt.setString(6, paymentMethod);
            pstmt.setString(7, notes);
            pstmt.setInt(8, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update transaction failed: " + e.getMessage());
            return false;
        }
    }

    // Delete transaction
    public boolean deleteTransaction(int id) {
        String sql = "DELETE FROM transactions WHERE transaction_id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete transaction failed: " + e.getMessage());
            return false;
        }
    }

    // Get total by type
    public double getTotalByType(String type) {
        String sql = "SELECT SUM(amount) as total FROM transactions WHERE type=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Get total by type failed: " + e.getMessage());
        }
        return 0.0;
    }

    // Get category spending with JOIN
    public Map<String, Double> getCategorySpending() {
        Map<String, Double> spending = new HashMap<>();
        String sql = """
            SELECT c.name as category, SUM(t.amount) as total 
            FROM transactions t 
            LEFT JOIN categories c ON t.category_id = c.category_id 
            WHERE t.type='Expense' 
            GROUP BY c.name
        """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String category = rs.getString("category");
                if (category == null) {
                    category = "Uncategorized";
                }
                spending.put(category, rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Category spending failed: " + e.getMessage());
        }
        return spending;
    }

    // Get monthly summary with advanced analytics
    public Map<String, Map<String, Object>> getMonthlySummary() {
        Map<String, Map<String, Object>> monthlyData = new HashMap<>();
        String sql = """
            SELECT 
                DATE_FORMAT(date, '%Y-%m') as month,
                SUM(CASE WHEN type='Income' THEN amount ELSE 0 END) as income,
                SUM(CASE WHEN type='Expense' THEN amount ELSE 0 END) as expense,
                COUNT(*) as transaction_count,
                AVG(amount) as avg_transaction
            FROM transactions 
            GROUP BY DATE_FORMAT(date, '%Y-%m')
            ORDER BY month
        """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String month = rs.getString("month");
                Map<String, Object> data = new HashMap<>();
                data.put("income", rs.getDouble("income"));
                data.put("expense", rs.getDouble("expense"));
                data.put("savings", rs.getDouble("income") - rs.getDouble("expense"));
                data.put("transaction_count", rs.getInt("transaction_count"));
                data.put("avg_transaction", rs.getDouble("avg_transaction"));
                monthlyData.put(month, data);
            }
        } catch (SQLException e) {
            System.err.println("Monthly summary failed: " + e.getMessage());
        }
        return monthlyData;
    }

    // Get budget vs actual comparison (COOL FEATURE #1)
    public Map<String, Map<String, Object>> getBudgetComparison() {
        Map<String, Map<String, Object>> comparison = new HashMap<>();
        String sql = """
            SELECT 
                c.name as category,
                b.budget_amount,
                COALESCE(SUM(t.amount), 0) as actual_spending,
                b.month_year
            FROM budgets b
            JOIN categories c ON b.category_id = c.category_id
            LEFT JOIN transactions t ON c.category_id = t.category_id 
                AND DATE_FORMAT(t.date, '%Y-%m') = b.month_year
                AND t.type = 'Expense'
            GROUP BY c.name, b.budget_amount, b.month_year
            HAVING b.month_year = DATE_FORMAT(CURDATE(), '%Y-%m')
        """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String category = rs.getString("category");
                Map<String, Object> data = new HashMap<>();
                data.put("budget", rs.getDouble("budget_amount"));
                data.put("actual", rs.getDouble("actual_spending"));
                data.put("remaining", rs.getDouble("budget_amount") - rs.getDouble("actual_spending"));
                data.put("month", rs.getString("month_year"));
                comparison.put(category, data);
            }
        } catch (SQLException e) {
            // Budget table might be empty
        }
        return comparison;
    }

    // Get financial goals progress (COOL FEATURE #2)
    public List<Map<String, Object>> getFinancialGoals() {
        List<Map<String, Object>> goals = new ArrayList<>();
        String sql = "SELECT * FROM financial_goals WHERE NOT completed ORDER BY deadline";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> goal = new HashMap<>();
                goal.put("id", rs.getInt("goal_id"));
                goal.put("name", rs.getString("name"));
                goal.put("target", rs.getDouble("target_amount"));
                goal.put("current", rs.getDouble("current_amount"));
                goal.put("progress", (rs.getDouble("current_amount") / rs.getDouble("target_amount")) * 100);
                goal.put("deadline", rs.getDate("deadline"));
                goals.add(goal);
            }
        } catch (SQLException e) {
            System.err.println("Get financial goals failed: " + e.getMessage());
        }
        return goals;
    }

    // Get spending trends (COOL FEATURE #3)
    public Map<String, Double> getSpendingTrends() {
        Map<String, Double> trends = new HashMap<>();
        String sql = """
            SELECT 
                c.name as category,
                SUM(t.amount) as total,
                COUNT(t.transaction_id) as frequency
            FROM transactions t
            JOIN categories c ON t.category_id = c.category_id
            WHERE t.type = 'Expense'
            AND t.date >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH)
            GROUP BY c.name
            ORDER BY total DESC
            LIMIT 5
        """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String category = rs.getString("category");
                double avgPerTransaction = rs.getDouble("total") / rs.getInt("frequency");
                trends.put(category, avgPerTransaction);
            }
        } catch (SQLException e) {
            System.err.println("Get spending trends failed: " + e.getMessage());
        }
        return trends;
    }

    // Add a budget (USER INPUT)
    public boolean addBudget(String categoryName, String monthYear, double amount) {
        Integer categoryId = getCategoryId(categoryName);
        if (categoryId == null) return false;

        String sql = "INSERT INTO budgets (category_id, month_year, budget_amount) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE budget_amount = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, monthYear);
            pstmt.setDouble(3, amount);
            pstmt.setDouble(4, amount);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Add budget failed: " + e.getMessage());
            return false;
        }
    }

    // Add a financial goal (USER INPUT)
    public boolean addFinancialGoal(String name, double targetAmount, LocalDate deadline) {
        String sql = "INSERT INTO financial_goals (name, target_amount, deadline) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, targetAmount);
            pstmt.setDate(3, Date.valueOf(deadline));
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Add financial goal failed: " + e.getMessage());
            return false;
        }
    }

    // Update goal progress (USER INPUT)
    public boolean updateGoalProgress(int goalId, double amount) {
        String sql = "UPDATE financial_goals SET current_amount = current_amount + ? WHERE goal_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, amount);
            pstmt.setInt(2, goalId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update goal progress failed: " + e.getMessage());
            return false;
        }
    }

    // Get transaction count
    public int getTransactionCount() {
        String sql = "SELECT COUNT(*) as count FROM transactions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.err.println("Get transaction count failed: " + e.getMessage());
        }
        return 0;
    }

    // Get average transaction amount
    public double getAverageTransaction() {
        String sql = "SELECT AVG(amount) as average FROM transactions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("average");
            }
        } catch (SQLException e) {
            System.err.println("Get average transaction failed: " + e.getMessage());
        }
        return 0.0;
    }

    // Get net worth over time (COOL FEATURE #4)
    public Map<String, Double> getNetWorthTrend() {
        Map<String, Double> netWorth = new HashMap<>();
        String sql = """
            SELECT 
                DATE_FORMAT(date, '%Y-%m') as month,
                SUM(CASE WHEN type='Income' THEN amount ELSE -amount END) as net
            FROM transactions 
            GROUP BY DATE_FORMAT(date, '%Y-%m')
            ORDER BY month
        """;

        double cumulative = 0;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cumulative += rs.getDouble("net");
                netWorth.put(rs.getString("month"), cumulative);
            }
        } catch (SQLException e) {
            System.err.println("Get net worth trend failed: " + e.getMessage());
        }
        return netWorth;
    }

    // Get monthly income vs expense comparison
    public Map<String, double[]> getMonthlyIncomeExpense() {
        Map<String, double[]> monthlyData = new HashMap<>();
        String sql = """
            SELECT 
                DATE_FORMAT(date, '%Y-%m') as month,
                SUM(CASE WHEN type='Income' THEN amount ELSE 0 END) as income,
                SUM(CASE WHEN type='Expense' THEN amount ELSE 0 END) as expense
            FROM transactions 
            GROUP BY DATE_FORMAT(date, '%Y-%m')
            ORDER BY month
        """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String month = rs.getString("month");
                double income = rs.getDouble("income");
                double expense = rs.getDouble("expense");
                monthlyData.put(month, new double[]{income, expense});
            }
        } catch (SQLException e) {
            System.err.println("Get monthly income expense failed: " + e.getMessage());
        }
        return monthlyData;
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Disconnect failed: " + e.getMessage());
        }
    }
}