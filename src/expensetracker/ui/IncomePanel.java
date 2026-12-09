package expensetracker.ui;

import expensetracker.dao.IncomeDAO;
import expensetracker.dao.SourceDAO;
import expensetracker.model.Income;
import expensetracker.model.IncomeSource;
import expensetracker.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class IncomePanel extends JPanel {

    private User currentUser;
    private IncomeDAO incomeDAO = new IncomeDAO();
    private SourceDAO sourceDAO = new SourceDAO();

    private JComboBox<IncomeSource> cmbSource;
    private JTextField txtAmount, txtDate, txtDescription;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private int selectedIncomeId = -1;

    public IncomePanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Income"));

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

        loadIncomeData();

        btnAdd.addActionListener(e -> addIncome());
        btnUpdate.addActionListener(e -> updateIncome());
        btnDelete.addActionListener(e -> deleteIncome());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadSources() {
        cmbSource.removeAllItems();
        List<IncomeSource> sources = sourceDAO.getIncomeSources();
        for (IncomeSource s : sources) {
            cmbSource.addItem(s);
        }
    }

    private void loadIncomeData() {
        tableModel.setRowCount(0);
        List<Income> list = incomeDAO.getAllIncome(currentUser.getUserId());
        for (Income income : list) {
            tableModel.addRow(new Object[]{
                income.getIncomeId(),
                income.getSourceName(),
                income.getAmount(),
                income.getIncomeDate(),
                income.getDescription()
            });
        }
    }

    private void addIncome() {
        try {
            Income income = new Income();
            income.setUserId(currentUser.getUserId());
            IncomeSource source = (IncomeSource) cmbSource.getSelectedItem();
            income.setSourceId(source.getSourceId());
            income.setAmount(Double.parseDouble(txtAmount.getText().trim()));
            income.setIncomeDate(Date.valueOf(txtDate.getText().trim()));
            income.setDescription(txtDescription.getText().trim());

            if (incomeDAO.addIncome(income)) {
                JOptionPane.showMessageDialog(this, "Income added successfully");
                loadIncomeData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add income");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void updateIncome() {
        if (selectedIncomeId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to update");
            return;
        }
        try {
            Income income = new Income();
            income.setIncomeId(selectedIncomeId);
            IncomeSource source = (IncomeSource) cmbSource.getSelectedItem();
            income.setSourceId(source.getSourceId());
            income.setAmount(Double.parseDouble(txtAmount.getText().trim()));
            income.setIncomeDate(Date.valueOf(txtDate.getText().trim()));
            income.setDescription(txtDescription.getText().trim());

            if (incomeDAO.updateIncome(income)) {
                JOptionPane.showMessageDialog(this, "Income updated successfully");
                loadIncomeData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update income");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void deleteIncome() {
        if (selectedIncomeId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (incomeDAO.deleteIncome(selectedIncomeId)) {
                JOptionPane.showMessageDialog(this, "Income deleted successfully");
                loadIncomeData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete income");
            }
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedIncomeId = (int) tableModel.getValueAt(row, 0);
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
        selectedIncomeId = -1;
        txtAmount.setText("");
        txtDate.setText("");
        txtDescription.setText("");
        table.clearSelection();
    }
}