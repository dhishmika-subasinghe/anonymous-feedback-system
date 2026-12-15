package com.sliit.feedback.report;

import com.sliit.feedback.analysis.QuestionAnalysisResult;
import com.sliit.feedback.analysis.SessionAnalysis;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Produces an aggregate report PDF only after the privacy threshold is met. */
@Service
public class PdfReportGenerator {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final ChartBuilder charts;

    /** Creates the PDF generator with a chart renderer.
     * @param charts chart renderer used in the report
     */
    public PdfReportGenerator(ChartBuilder charts) { this.charts = charts; }

    /** Generates the report bytes. Student identifiers and access codes are never accepted here.
     * @param analysis aggregate session analysis
     * @return generated PDF bytes
     */
    public byte[] generate(SessionAnalysis analysis) {
        if (analysis == null) throw new IllegalArgumentException("Session analysis is required");
        if (!analysis.reportReadiness().eligible()) {
            throw new IllegalStateException("Report withheld: minimum response threshold was not met");
        }
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            summaryPage(document, analysis);
            chartsPage(document, analysis);
            detailsPages(document, analysis);
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create feedback PDF", exception);
        }
    }

    private void summaryPage(PDDocument document, SessionAnalysis analysis) throws IOException {
        try (Page page = new Page(document, "Anonymous Student Feedback Report")) {
            page.line("Group E | SLIIT Faculty of Engineering | EC2493", 11);
            page.line("", 8);
            page.line("Module: " + analysis.moduleCode() + " - " + analysis.moduleName(), 16);
            page.line("Lecturer: " + analysis.lecturerName(), 12);
            page.line("Semester: " + analysis.semester(), 12);
            page.line("Closed: " + DATE.format(analysis.closedAt()), 12);
            page.line("", 8);
            page.line("Executive summary", 14);
            page.line("Responses: " + analysis.summary().responseCount() + " / " + analysis.summary().enrolment(), 11);
            page.line(String.format(java.util.Locale.ROOT, "Response rate: %.1f%%", analysis.summary().responseRatePercent()), 11);
            page.line(analysis.summary().overallScore().isPresent()
                    ? String.format(java.util.Locale.ROOT, "Overall rating average: %.2f / 5", analysis.summary().overallScore().getAsDouble())
                    : "No rating answers were submitted", 11);
            page.line("", 8);
            page.line("Strengths", 13);
            for (String item : analysis.insights().strengths()) page.line("- " + item, 10);
            if (analysis.insights().strengths().isEmpty()) page.line("Not enough rating evidence to list strengths.", 10);
            page.line("", 8);
            page.line("Areas to improve", 13);
            for (String item : analysis.insights().improvementAreas()) page.line("- " + item, 10);
            if (analysis.insights().improvementAreas().isEmpty()) page.line("No low-scoring section was identified.", 10);
        }
    }

    private void chartsPage(PDDocument document, SessionAnalysis analysis) throws IOException {
        PDPage pdfPage = new PDPage(PDRectangle.A4);
        document.addPage(pdfPage);
        try (PDPageContentStream stream = new PDPageContentStream(document, pdfPage)) {
            stream.drawImage(PDImageXObject.createFromByteArray(document, charts.sectionScores(analysis), "section-scores"), 45, 440, 500, 260);
            stream.drawImage(PDImageXObject.createFromByteArray(document, charts.ratingDistribution(analysis), "rating-distribution"), 45, 130, 500, 260);
        }
    }

    private void detailsPages(PDDocument document, SessionAnalysis analysis) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Question results");
        for (QuestionAnalysisResult question : analysis.questions()) {
            lines.add(question.section() + " | " + question.questionType() + " | " + question.questionText());
            lines.add("Answers: " + question.answerCount());
            question.ratingStatistics().ifPresent(stats -> lines.add(String.format(java.util.Locale.ROOT,
                    "Mean %.2f, median %.2f, modes %s", stats.mean(), stats.median(), stats.modes())));
            if (!question.answerDistribution().isEmpty()) lines.add("Distribution: " + question.answerDistribution());
            question.commentAnalysis().ifPresent(comment -> lines.add("Comment sentiment (simple word list): " + comment.sentiment()
                    + ", frequent words: " + comment.keywordFrequency()));
            lines.add("");
        }
        lines.add("Anonymized comments (common identifiers are masked)");
        for (QuestionAnalysisResult question : analysis.questions()) {
            for (String comment : question.textAnswers()) lines.add("- " + comment);
        }
        lines.add("");
        lines.add("Methodology: Rating statistics describe submitted answers. Comment sentiment uses the configured word lists and is a simple guide, not a definitive interpretation. Small groups are withheld using the minimum response threshold.");
        Page page = new Page(document, lines.remove(0));
        try {
            for (String line : lines) page.line(line, 10);
        } finally { page.close(); }
    }

    private static final class Page implements AutoCloseable {
        private final PDDocument document;
        private PDPageContentStream stream;
        private float y = 790;

        Page(PDDocument document, String title) throws IOException {
            this.document = document;
            openNextPage();
            line(title, 18);
            line("", 10);
        }

        void line(String value, int size) throws IOException {
            String safe = value == null ? "" : value.replaceAll("[^\\x20-\\x7E]", "?");
            for (int start = 0; start < Math.max(1, safe.length()); start += 92) {
                if (y < 50) openNextPage();
                String part = safe.isEmpty() ? "" : safe.substring(start, Math.min(start + 92, safe.length()));
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), size);
                stream.newLineAtOffset(45, y);
                stream.showText(part);
                stream.endText();
                y -= size + 8;
            }
        }

        private void openNextPage() throws IOException {
            if (stream != null) stream.close();
            PDPage next = new PDPage(PDRectangle.A4);
            document.addPage(next);
            stream = new PDPageContentStream(document, next);
            y = 790;
        }

        @Override public void close() throws IOException { if (stream != null) stream.close(); }
    }
}
