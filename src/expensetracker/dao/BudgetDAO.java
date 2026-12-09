package expensetracker.dao;

import expensetracker.db.DBConnection;
import expensetracker.model.Budget;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

    public boolean addBudget(Budget budget) {
        String sql = "INSERT INTO budget (user_id, category, budget_amount, month_year) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, budget.getUserId());
            ps.setString(2, budget.getCategory());
            ps.setDouble(3, budget.getBudgetAmount());
            ps.setString(4, budget.getMonthYear());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBudget(Budget budget) {
        String sql = "UPDATE budget SET category=?, budget_amount=?, month_year=? WHERE budget_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, budget.getCategory());
            ps.setDouble(2, budget.getBudgetAmount());
            ps.setString(3, budget.getMonthYear());
            ps.setInt(4, budget.getBudgetId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteBudget(int budgetId) {
        String sql = "DELETE FROM budget WHERE budget_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, budgetId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Budget> getBudgets(int userId, String monthYear) {
        List<Budget> list = new ArrayList<>();
        String sql;
        if (monthYear == null || monthYear.isEmpty()) {
            sql = "SELECT * FROM budget WHERE user_id=? ORDER BY month_year DESC";
        } else {
            sql = "SELECT * FROM budget WHERE user_id=? AND month_year=? ORDER BY category";
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (monthYear != null && !monthYear.isEmpty()) {
                ps.setString(2, monthYear);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Budget b = new Budget();
                b.setBudgetId(rs.getInt("budget_id"));
                b.setUserId(rs.getInt("user_id"));
                b.setCategory(rs.getString("category"));
                b.setBudgetAmount(rs.getDouble("budget_amount"));
                b.setMonthYear(rs.getString("month_year"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}