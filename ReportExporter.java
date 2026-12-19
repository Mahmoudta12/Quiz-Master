package quizapp.service;

import quizapp.model.Attempt;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Writes results to a CSV file that opens directly in Excel. */
public final class ReportExporter {
    private ReportExporter() { }

    public static void exportCsv(List<Attempt> attempts, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) {
            out.write('\uFEFF'); // BOM so Excel reads UTF-8 names correctly
            out.println("Student,Quiz,Score,Total,Percent,Result,Duration,Submitted");
            for (Attempt a : attempts) {
                out.println(String.join(",",
                        csv(a.getStudentName()), csv(a.getQuizTitle()),
                        String.valueOf(a.getScore()), String.valueOf(a.getTotalPoints()),
                        String.format("%.1f", a.getPercent()), a.isPassed() ? "Passed" : "Failed",
                        a.getFormattedDuration(), csv(a.getFormattedDate())));
            }
        }
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
