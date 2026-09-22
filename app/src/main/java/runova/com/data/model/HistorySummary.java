package runova.com.data.model;

/**
 * V2 - History summary statistics POJO
 * Used in History screen to display aggregated performance data
 * 
 * @version 2.0
 */
public class HistorySummary {
    public int completed;
    public int pending;
    public int missed;
    
    public HistorySummary(int completed, int pending, int missed) {
        this.completed = completed;
        this.pending = pending;
        this.missed = missed;
    }
    
    public int getTotal() {
        return completed + pending + missed;
    }
    
    public int getPerformancePercent() {
        int total = getTotal();
        if (total == 0) return 0;
        return (int) ((completed * 100.0) / total);
    }
}
