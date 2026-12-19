package quizapp.ui;

import quizapp.model.Attempt;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Table model used by every screen that lists results. */
public class AttemptTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Student", "Quiz", "Score", "Percent", "Result", "Time", "Submitted"};
    private List<Attempt> attempts = new ArrayList<>();

    public void setAttempts(List<Attempt> attempts) {
        this.attempts = new ArrayList<>(attempts);
        fireTableDataChanged();
    }

    public Attempt getAttempt(int row) { return attempts.get(row); }
    public List<Attempt> getAttempts() { return attempts; }

    @Override public int getRowCount() { return attempts.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int c) { return COLUMNS[c]; }

    @Override
    public Object getValueAt(int row, int col) {
        Attempt a = attempts.get(row);
        switch (col) {
            case 0: return a.getStudentName();
            case 1: return a.getQuizTitle();
            case 2: return a.getScore() + " / " + a.getTotalPoints();
            case 3: return String.format("%.0f%%", a.getPercent());
            case 4: return a.isPassed() ? "Passed" : "Failed";
            case 5: return a.getFormattedDuration();
            default: return a.getFormattedDate();
        }
    }
}
