package expensetracker.dao;

import expensetracker.db.DBConnection;
import expensetracker.model.Expense;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expense (user_id, source_id, amount, expense_date, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, expense.getUserId());
            ps.setInt(2, expense.getSourceId());
            ps.setDouble(3, expense.getAmount());
            ps.setDate(4, expense.getExpenseDate());
            ps.setString(5, expense.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expense SET source_id=?, amount=?, expense_date=?, description=? WHERE expense_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, expense.getSourceId());
            ps.setDouble(2, expense.getAmount());
            ps.setDate(3, expense.getExpenseDate());
            ps.setString(4, expense.getDescription());
            ps.setInt(5, expense.getExpenseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteExpense(int expenseId) {
        String sql = "DELETE FROM expense WHERE expense_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Expense> getAllExpenses(int userId) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.*, s.source_name FROM expense e JOIN expense_source s ON e.source_id = s.source_id " +
                      "WHERE e.user_id=? ORDER BY e.expense_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalExpense(int userId, String startDate, String endDate) {
        double total = 0;
        String sql = "SELECT SUM(amount) AS total FROM expense WHERE user_id=? AND expense_date BETWEEN ? AND ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, startDate);
            ps.setString(3, endDate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    public List<Object[]> getExpenseSummaryByCategory(int userId, String startDate, String endDate) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.source_name, SUM(e.amount) AS total FROM expense e JOIN expense_source s ON e.source_id = s.source_id " +
                      "WHERE e.user_id=? AND e.expense_date BETWEEN ? AND ? GROUP BY s.source_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, startDate);
            ps.setString(3, endDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString("source_name"), rs.getDouble("total")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalExpenseByCategoryAndMonth(int userId, String category, String monthYear) {
        double total = 0;
        String sql = "SELECT SUM(e.amount) AS total FROM expense e JOIN expense_source s ON e.source_id = s.source_id " +
                      "WHERE e.user_id=? AND s.source_name=? AND DATE_FORMAT(e.expense_date, '%Y-%m')=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.setString(3, monthYear);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense expense = new Expense();
        expense.setExpenseId(rs.getInt("expense_id"));
        expense.setUserId(rs.getInt("user_id"));
        expense.setSourceId(rs.getInt("source_id"));
        expense.setSourceName(rs.getString("source_name"));
        expense.setAmount(rs.getDouble("amount"));
        expense.setExpenseDate(rs.getDate("expense_date"));
        expense.setDescription(rs.getString("description"));
        return expense;
    }
}