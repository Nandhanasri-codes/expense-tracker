package expensetracker.ui;

import expensetracker.dao.ExpenseDAO;
import expensetracker.dao.SourceDAO;
import expensetracker.model.Expense;
import expensetracker.model.ExpenseSource;
import expensetracker.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class ExpensePanel extends JPanel {

    private User currentUser;
    private ExpenseDAO expenseDAO = new ExpenseDAO();
    private SourceDAO sourceDAO = new SourceDAO();

    private JComboBox<ExpenseSource> cmbSource;
    private JTextField txtAmount, txtDate, txtDescription;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private int selectedExpenseId = -1;

    public ExpensePanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Expense"));

        formPanel.add(new JLabel("Source:"));
        cmbSource = new JComboBox<>();
        loadSources();
        formPanel.add(cmbSource);

        formPanel.add(new JLabel("Amount:"));
        txtAmount = new JTextField();
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField();
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Description:"));
        txtDescription = new JTextField();
        formPanel.add(txtDescription);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Source", "Amount", "Date", "Description"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadExpenseData();

        btnAdd.addActionListener(e -> addExpense());
        btnUpdate.addActionListener(e -> updateExpense());
        btnDelete.addActionListener(e -> deleteExpense());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadSources() {
        cmbSource.removeAllItems();
        List<ExpenseSource> sources = sourceDAO.getExpenseSources();
        for (ExpenseSource s : sources) {
            cmbSource.addItem(s);
        }
    }

    private void loadExpenseData() {
        tableModel.setRowCount(0);
        List<Expense> list = expenseDAO.getAllExpenses(currentUser.getUserId());
        for (Expense expense : list) {
            tableModel.addRow(new Object[]{
                expense.getExpenseId(),
                expense.getSourceName(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getDescription()
            });
        }
    }

    private void addExpense() {
        try {
            Expense expense = new Expense();
            expense.setUserId(currentUser.getUserId());
            ExpenseSource source = (ExpenseSource) cmbSource.getSelectedItem();
            expense.setSourceId(source.getSourceId());
            expense.setAmount(Double.parseDouble(txtAmount.getText().trim()));
            expense.setExpenseDate(Date.valueOf(txtDate.getText().trim()));
            expense.setDescription(txtDescription.getText().trim());

            if (expenseDAO.addExpense(expense)) {
                JOptionPane.showMessageDialog(this, "Expense added successfully");
                loadExpenseData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add expense");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void updateExpense() {
        if (selectedExpenseId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to update");
            return;
        }
        try {
            Expense expense = new Expense();
            expense.setExpenseId(selectedExpenseId);
            ExpenseSource source = (ExpenseSource) cmbSource.getSelectedItem();
            expense.setSourceId(source.getSourceId());
            expense.setAmount(Double.parseDouble(txtAmount.getText().trim()));
            expense.setExpenseDate(Date.valueOf(txtDate.getText().trim()));
            expense.setDescription(txtDescription.getText().trim());

            if (expenseDAO.updateExpense(expense)) {
                JOptionPane.showMessageDialog(this, "Expense updated successfully");
                loadExpenseData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update expense");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void deleteExpense() {
        if (selectedExpenseId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (expenseDAO.deleteExpense(selectedExpenseId)) {
                JOptionPane.showMessageDialog(this, "Expense deleted successfully");
                loadExpenseData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete expense");
            }
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedExpenseId = (int) tableModel.getValueAt(row, 0);
            String sourceName = (String) tableModel.getValueAt(row, 1);
            for (int i = 0; i < cmbSource.getItemCount(); i++) {
                if (cmbSource.getItemAt(i).getSourceName().equals(sourceName)) {
                    cmbSource.setSelectedIndex(i);
                    break;
                }
            }
            txtAmount.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            txtDate.setText(String.valueOf(tableModel.getValueAt(row, 3)));
            txtDescription.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        }
    }

    private void clearForm() {
        selectedExpenseId = -1;
        txtAmount.setText("");
        txtDate.setText("");
        txtDescription.setText("");
        table.clearSelection();
    }
}