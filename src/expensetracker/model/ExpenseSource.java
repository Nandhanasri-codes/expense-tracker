package expensetracker.model;

public class ExpenseSource {
    private int sourceId;
    private String sourceName;

    public ExpenseSource() {}

    public ExpenseSource(int sourceId, String sourceName) {
        this.sourceId = sourceId;
        this.sourceName = sourceName;
    }

    public int getSourceId() { return sourceId; }
    public void setSourceId(int sourceId) { this.sourceId = sourceId; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    @Override
    public String toString() { return sourceName; }
}