package expensetracker.dao;

import expensetracker.db.DBConnection;
import expensetracker.model.ExpenseSource;
import expensetracker.model.IncomeSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SourceDAO {

    public List<IncomeSource> getIncomeSources() {
        List<IncomeSource> list = new ArrayList<>();
        String sql = "SELECT * FROM income_source ORDER BY source_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new IncomeSource(rs.getInt("source_id"), rs.getString("source_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ExpenseSource> getExpenseSources() {
        List<ExpenseSource> list = new ArrayList<>();
        String sql = "SELECT * FROM expense_source ORDER BY source_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ExpenseSource(rs.getInt("source_id"), rs.getString("source_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addIncomeSource(String name) {
        String sql = "INSERT INTO income_source (source_name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addExpenseSource(String name) {
        String sql = "INSERT INTO expense_source (source_name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}