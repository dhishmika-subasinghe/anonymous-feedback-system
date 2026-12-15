package com.sliit.feedback.report;

import com.sliit.feedback.analysis.AnalysisSummary;
import com.sliit.feedback.analysis.FeedbackInsights;
import com.sliit.feedback.analysis.ReportReadiness;
import com.sliit.feedback.analysis.SessionAnalysis;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PdfReportGeneratorTest {
    @TempDir Path temporaryDirectory;

    @Test
    void generatesReadablePdfWithSummaryAndCharts() throws Exception {
        byte[] pdf = new PdfReportGenerator(new ChartBuilder()).generate(sample(true));

        try (var document = Loader.loadPDF(pdf)) {
            assertTrue(document.getNumberOfPages() >= 3);
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Anonymous Student Feedback Report"));
            assertTrue(text.contains("Group E | SLIIT Faculty of Engineering | EC2493"));
            assertTrue(text.contains("Response rate: 60.0%"));
            assertTrue(text.contains("LECTURER (average 4.50/5)"));
        }
    }

    @Test
    void refusesToGenerateAReportBelowThePrivacyThreshold() {
        assertThrows(IllegalStateException.class,
                () -> new PdfReportGenerator(new ChartBuilder()).generate(sample(false)));
    }

    @Test
    void storesReportWithModuleLevelLecturerAndDateInName() throws Exception {
        SessionAnalysis analysis = sample(true);
        byte[] pdf = new PdfReportGenerator(new ChartBuilder()).generate(analysis);
        Path saved = new ReportStorage(temporaryDirectory.toString()).save(analysis, pdf);
        String expectedDate = analysis.closedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        assertTrue(saved.getFileName().toString().contains("EC2943-level-2-LIC-LIC-" + expectedDate));
        assertTrue(Files.size(saved) > 100);
    }

    @Test
    void refusesToStoreIneligibleReport() {
        SessionAnalysis analysis = sample(false);
        assertThrows(IllegalStateException.class,
                () -> new ReportStorage(temporaryDirectory.toString()).save(analysis, new byte[]{1}));
    }

    private SessionAnalysis sample(boolean eligible) {
        return new SessionAnalysis(9, "EC2943", "OOP", "LIC", "S1", LocalDateTime.now(),
                new AnalysisSummary(12, 20, 60, OptionalDouble.of(4.5), Map.of("LECTURER", 4.5)),
                List.of(), new FeedbackInsights(List.of("LECTURER (average 4.50/5)"), List.of()),
                new ReportReadiness(eligible, eligible ? 12 : 2, 5, eligible ? "ready" : "withheld"));
    }
}
