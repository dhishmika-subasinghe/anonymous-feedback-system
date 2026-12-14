package com.sliit.feedback.report;

import com.sliit.feedback.analysis.SessionAnalysis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Saves generated report bytes outside the source tree using a safe descriptive name. */
@Service
public class ReportStorage {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final Path reportDirectory;

    /** Creates report storage using the configured output directory.
     * @param reportDirectory configured folder for generated reports
     */
    public ReportStorage(@Value("${feedback.report-dir}") String reportDirectory) {
        this.reportDirectory = Path.of(reportDirectory).toAbsolutePath().normalize();
    }

    /** Writes a report for an eligible session and returns the saved path.
     * @param analysis aggregate results for the session
     * @param pdf generated PDF bytes
     * @return path of the saved PDF
     * @throws IllegalArgumentException when either input is missing or the filename is unsafe
     * @throws IllegalStateException when the session is ineligible or the file cannot be saved
     */
    public Path save(SessionAnalysis analysis, byte[] pdf) {
        if (analysis == null || pdf == null || pdf.length == 0) throw new IllegalArgumentException("Analysis and PDF are required");
        if (!analysis.reportReadiness().eligible()) throw new IllegalStateException("An ineligible session cannot have a stored report");
        try {
            Files.createDirectories(reportDirectory);
            String module = safePart(analysis.moduleCode());
            String lecturer = safePart(analysis.lecturerName());
            String levelDigits = analysis.moduleCode().replaceAll("^[A-Za-z]+", "").replaceAll("[^0-9].*$", "");
            String level = levelDigits.isBlank() ? "unknown" : levelDigits.substring(0, 1);
            String fileName = String.format(Locale.ROOT, "%s-level-%s-LIC-%s-%s-session-%d.pdf",
                    module, level, lecturer, DATE.format(analysis.closedAt()), analysis.sessionId());
            Path destination = reportDirectory.resolve(fileName).normalize();
            if (!destination.getParent().equals(reportDirectory)) throw new IllegalArgumentException("Unsafe report name");
            Files.write(destination, pdf);
            return destination;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save report file", exception);
        }
    }

    private String safePart(String value) {
        if (value == null || value.isBlank()) return "unknown";
        String safe = value.replaceAll("[^A-Za-z0-9_-]+", "_").replaceAll("^_+|_+$", "");
        return safe.isBlank() ? "unknown" : safe;
    }
}
