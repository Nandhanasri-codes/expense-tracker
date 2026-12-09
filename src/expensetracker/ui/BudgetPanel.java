package expensetracker.ui;

import expensetracker.dao.BudgetDAO;
import expensetracker.dao.ExpenseDAO;
import expensetracker.dao.SourceDAO;
import expensetracker.model.Budget;
import expensetracker.model.ExpenseSource;
import expensetracker.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BudgetPanel extends JPanel {

    private User currentUser;
    private BudgetDAO budgetDAO = new BudgetDAO();
    private ExpenseDAO expenseDAO = new ExpenseDAO();
    private SourceDAO sourceDAO = new SourceDAO();

    private JComboBox<ExpenseSource> cmbCategory;
    private JTextField txtAmount, txtMonthYear;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh;
    private int selectedBudgetId = -1;

    public BudgetPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        // ---------- FORM PANEL (GridBagLayout) ----------
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Set / Update Budget"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        // Row 0, Col 0: Category label
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Category (Expense Source):"), gbc);

        // Row 0, Col 1: Category combo
        cmbCategory = new JComboBox<>();
        loadCategories();
        cmbCategory.setPreferredSize(new Dimension(180, 26));
        gbc.gridx = 1; gbc.weightx = 0;
        formPanel.add(cmbCategory, gbc);

        // Row 0, Col 2: Budget Amount label
        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Budget Amount:"), gbc);

        // Row 0, Col 3: Budget Amount field
        txtAmount = new JTextField();
        txtAmount.setPreferredSize(new Dimension(150, 26));
        gbc.gridx = 3; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtAmount, gbc);

        // Row 1, Col 0: Month-Year label
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Month-Year (yyyy-MM):"), gbc);

        // Row 1, Col 1: Month-Year field
        txtMonthYear = new JTextField();
        txtMonthYear.setPreferredSize(new Dimension(180, 26));
        gbc.gridx = 1; gbc.weightx = 0;
        formPanel.add(txtMonthYear, gbc);

        // Row 1, Col 2-3: empty filler so the form doesn't stretch oddly
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(Box.createHorizontalGlue(), gbc);

        // ---------- BUTTON PANEL ----------
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnRefresh = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ---------- TABLE ----------
        tableModel = new DefaultTableModel(new Object[]{"ID", "Category", "Budget Amount", "Month-Year", "Spent", "Remaining"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadBudgetData();

        btnAdd.addActionListener(e -> addBudget());
        btnUpdate.addActionListener(e -> updateBudget());
        btnDelete.addActionListener(e -> deleteBudget());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadBudgetData());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadCategories() {
        cmbCategory.removeAllItems();
        List<ExpenseSource> sources = sourceDAO.getExpenseSources();
        for (ExpenseSource s : sources) {
            cmbCategory.addItem(s);
        }
    }

    private void loadBudgetData() {
        tableModel.setRowCount(0);
        List<Budget> list = budgetDAO.getBudgets(currentUser.getUserId(), null);
        for (Budget b : list) {
            double spent = expenseDAO.getTotalExpenseByCategoryAndMonth(currentUser.getUserId(), b.getCategory(), b.getMonthYear());
            double remaining = b.getBudgetAmount() - spent;
            tableModel.addRow(new Object[]{
                b.getBudgetId(),
                b.getCategory(),
                b.getBudgetAmount(),
                b.getMonthYear(),
                spent,
                remaining
            });
        }
    }

    private void addBudget() {
        try {
            Budget budget = new Budget();
            budget.setUserId(currentUser.getUserId());
            ExpenseSource category = (ExpenseSource) cmbCategory.getSelectedItem();
            budget.setCategory(category.getSourceName());
            budget.setBudgetAmount(Double.parseDouble(txtAmount.getText().trim()));
            budget.setMonthYear(txtMonthYear.getText().trim());

            if (budgetDAO.addBudget(budget)) {
                JOptionPane.showMessageDialog(this, "Budget added successfully");
                loadBudgetData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add budget");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void updateBudget() {
        if (selectedBudgetId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to update");
            return;
        }
        try {
            Budget budget = new Budget();
            budget.setBudgetId(selectedBudgetId);
            ExpenseSource category = (ExpenseSource) cmbCategory.getSelectedItem();
            budget.setCategory(category.getSourceName());
            budget.setBudgetAmount(Double.parseDouble(txtAmount.getText().trim()));
            budget.setMonthYear(txtMonthYear.getText().trim());

            if (budgetDAO.updateBudget(budget)) {
                JOptionPane.showMessageDialog(this, "Budget updated successfully");
                loadBudgetData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update budget");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void deleteBudget() {
        if (selectedBudgetId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this budget?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (budgetDAO.deleteBudget(selectedBudgetId)) {
                JOptionPane.showMessageDialog(this, "Budget deleted successfully");
                loadBudgetData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete budget");
            }
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedBudgetId = (int) tableModel.getValueAt(row, 0);
            String categoryName = String.valueOf(tableModel.getValueAt(row, 1));
            for (int i = 0; i < cmbCategory.getItemCount(); i++) {
                if (cmbCategory.getItemAt(i).getSourceName().equals(categoryName)) {
                    cmbCategory.setSelectedIndex(i);
                    break;
                }
            }
            txtAmount.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            txtMonthYear.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        }
    }

    private void clearForm() {
        selectedBudgetId = -1;
        txtAmount.setText("");
        txtMonthYear.setText("");
        table.clearSelection();
    }
}