package expensetracker.model;

import java.sql.Date;

public class Income {
    private int incomeId;
    private int userId;
    private int sourceId;
    private String sourceName;
    private double amount;
    private Date incomeDate;
    private String description;

    public Income() {}

    public int getIncomeId() { return incomeId; }
    public void setIncomeId(int incomeId) { this.incomeId = incomeId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getSourceId() { return sourceId; }
    public void setSourceId(int sourceId) { this.sourceId = sourceId; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getIncomeDate() { return incomeDate; }
    public void setIncomeDate(Date incomeDate) { this.incomeDate = incomeDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}