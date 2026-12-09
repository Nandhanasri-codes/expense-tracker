package expensetracker.model;

public class IncomeSource {
    private int sourceId;
    private String sourceName;

    public IncomeSource() {}

    public IncomeSource(int sourceId, String sourceName) {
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