package expensetracker.dao;

import expensetracker.db.DBConnection;
import expensetracker.model.Income;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IncomeDAO {

    public boolean addIncome(Income income) {
        String sql = "INSERT INTO income (user_id, source_id, amount, income_date, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, income.getUserId());
            ps.setInt(2, income.getSourceId());
            ps.setDouble(3, income.getAmount());
            ps.setDate(4, income.getIncomeDate());
            ps.setString(5, income.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateIncome(Income income) {
        String sql = "UPDATE income SET source_id=?, amount=?, income_date=?, description=? WHERE income_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, income.getSourceId());
            ps.setDouble(2, income.getAmount());
            ps.setDate(3, income.getIncomeDate());
            ps.setString(4, income.getDescription());
            ps.setInt(5, income.getIncomeId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteIncome(int incomeId) {
        String sql = "DELETE FROM income WHERE income_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, incomeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Income> getAllIncome(int userId) {
        List<Income> list = new ArrayList<>();
        String sql = "SELECT i.*, s.source_name FROM income i JOIN income_source s ON i.source_id = s.source_id " +
                      "WHERE i.user_id=? ORDER BY i.income_date DESC";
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

    public double getTotalIncome(int userId, String startDate, String endDate) {
        double total = 0;
        String sql = "SELECT SUM(amount) AS total FROM income WHERE user_id=? AND income_date BETWEEN ? AND ?";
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

    private Income mapRow(ResultSet rs) throws SQLException {
        Income income = new Income();
        income.setIncomeId(rs.getInt("income_id"));
        income.setUserId(rs.getInt("user_id"));
        income.setSourceId(rs.getInt("source_id"));
        income.setSourceName(rs.getString("source_name"));
        income.setAmount(rs.getDouble("amount"));
        income.setIncomeDate(rs.getDate("income_date"));
        income.setDescription(rs.getString("description"));
        return income;
    }
}