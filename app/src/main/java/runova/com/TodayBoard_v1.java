package runova.com;

import java.util.ArrayList;
import java.util.List;

import runova.com.data.model.Level;

/**
 * V1 - Resolved daily board for the task screens.
 *
 * Holds everything a task screen needs to render: the level, the date label,
 * the counts, the progress value and the status sections.
 *
 * Progress is derived on read and never persisted, per RULES.md section 2.
 *
 * @version 1.0
 */
public class TodayBoard_v1 {

    private Level level;
    private String levelLabel;
    private String dateLabel;
    private int completedCount;
    private int pendingCount;
    private int missedCount;
    private int totalCount;
    private int progressPercent;
    private String summaryLine;
    private List<TaskSection_v1> sections;

    public TodayBoard_v1() {
        this.sections = new ArrayList<>();
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public String getLevelLabel() {
        return levelLabel;
    }

    public void setLevelLabel(String levelLabel) {
        this.levelLabel = levelLabel;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public void setDateLabel(String dateLabel) {
        this.dateLabel = dateLabel;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }

    public int getMissedCount() {
        return missedCount;
    }

    public void setMissedCount(int missedCount) {
        this.missedCount = missedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getSummaryLine() {
        return summaryLine;
    }

    public void setSummaryLine(String summaryLine) {
        this.summaryLine = summaryLine;
    }

    public List<TaskSection_v1> getSections() {
        return sections;
    }

    public void setSections(List<TaskSection_v1> sections) {
        this.sections = sections != null ? sections : new ArrayList<TaskSection_v1>();
    }
}