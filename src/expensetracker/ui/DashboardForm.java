package expensetracker.ui;

import expensetracker.model.User;

import javax.swing.*;

public class DashboardForm extends JFrame {

    public DashboardForm(User user) {
        setTitle("Personal Expense Tracker - Dashboard (" + user.getFullName() + ")");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Income", new IncomePanel(user));
        tabbedPane.addTab("Expenses", new ExpensePanel(user));
        tabbedPane.addTab("Budget", new BudgetPanel(user));
        tabbedPane.addTab("Reports", new ReportPanel(user));

        add(tabbedPane);
        setVisible(true);
    }
}