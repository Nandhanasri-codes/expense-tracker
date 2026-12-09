package expensetracker.ui;

import expensetracker.dao.ExpenseDAO;
import expensetracker.dao.IncomeDAO;
import expensetracker.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class ReportPanel extends JPanel {

    private User currentUser;
    private IncomeDAO incomeDAO = new IncomeDAO();
    private ExpenseDAO expenseDAO = new ExpenseDAO();

    private JComboBox<String> cmbReportType;
    private JTextField txtDate;
    private JButton btnGenerate;
    private JLabel lblTotalIncome, lblTotalExpense, lblBalance;
    private DefaultTableModel tableModel;
    private JTable table;
    private ChartPanel chartPanel;

    public ReportPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Report Type:"));
        cmbReportType = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "Yearly"});
        topPanel.add(cmbReportType);

        topPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField(10);
        txtDate.setText(LocalDate.now().toString());
        topPanel.add(txtDate);

        btnGenerate = new JButton("Generate Report");
        topPanel.add(btnGenerate);

        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        lblTotalIncome = new JLabel("Total Income: 0.00");
        lblTotalExpense = new JLabel("Total Expense: 0.00");
        lblBalance = new JLabel("Balance: 0.00");
        summaryPanel.add(lblTotalIncome);
        summaryPanel.add(lblTotalExpense);
        summaryPanel.add(lblBalance);
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));

        centerPanel.add(summaryPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Category", "Total Expense"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(300, 250));

        chartPanel = new ChartPanel();

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(scrollPane, BorderLayout.WEST);
        bottomPanel.add(chartPanel, BorderLayout.CENTER);

        centerPanel.add(bottomPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> generateReport());

        generateReport();
    }

    private void generateReport() {
        try {
            String reportType = (String) cmbReportType.getSelectedItem();
            LocalDate date = LocalDate.parse(txtDate.getText().trim());
            LocalDate startDate, endDate;

            switch (reportType) {
                case "Daily":
                    startDate = date;
                    endDate = date;
                    break;
                case "Weekly":
                    startDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    endDate = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                    break;
                case "Monthly":
                    startDate = date.with(TemporalAdjusters.firstDayOfMonth());
                    endDate = date.with(TemporalAdjusters.lastDayOfMonth());
                    break;
                case "Yearly":
                    startDate = date.withDayOfYear(1);
                    endDate = date.withDayOfYear(date.lengthOfYear());
                    break;
                default:
                    startDate = date;
                    endDate = date;
            }

            String start = startDate.toString();
            String end = endDate.toString();

            double totalIncome = incomeDAO.getTotalIncome(currentUser.getUserId(), start, end);
            double totalExpense = expenseDAO.getTotalExpense(currentUser.getUserId(), start, end);
            double balance = totalIncome - totalExpense;

            lblTotalIncome.setText("Total Income: " + String.format("%.2f", totalIncome));
            lblTotalExpense.setText("Total Expense: " + String.format("%.2f", totalExpense));
            lblBalance.setText("Balance: " + String.format("%.2f", balance));

            tableModel.setRowCount(0);
            List<Object[]> summary = expenseDAO.getExpenseSummaryByCategory(currentUser.getUserId(), start, end);
            for (Object[] row : summary) {
                tableModel.addRow(row);
            }

            chartPanel.setData(summary);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use yyyy-MM-dd. " + ex.getMessage());
        }
    }
}