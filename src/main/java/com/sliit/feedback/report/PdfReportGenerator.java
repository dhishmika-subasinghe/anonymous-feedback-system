package com.sliit.feedback.report;

import com.sliit.feedback.analysis.QuestionAnalysisResult;
import com.sliit.feedback.analysis.SessionAnalysis;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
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
import java.util.Locale;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

/** Produces a branded aggregate report only after the privacy threshold is met. */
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
            PDDocumentInformation info = document.getDocumentInformation();
            info.setTitle("Group E - Anonymous Student Feedback Report - " + analysis.moduleCode());
            info.setAuthor("Group E | SLIIT Faculty of Engineering");
            info.setSubject("Anonymous aggregate module feedback");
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
            page.section("Module details");
            page.line(analysis.moduleCode() + " - " + analysis.moduleName(), 16);
            page.line("Lecturer: " + analysis.lecturerName(), 11);
            page.line("Semester: " + analysis.semester(), 11);
            page.line("Closed: " + DATE.format(analysis.closedAt()), 11);
            page.section("Executive summary");
            page.line("Responses: " + analysis.summary().responseCount() + " / " + analysis.summary().enrolment(), 12);
            page.line(String.format(Locale.ROOT, "Response rate: %.1f%%", analysis.summary().responseRatePercent()), 12);
            page.line(analysis.summary().overallScore().isPresent()
                    ? String.format(Locale.ROOT, "Overall rating average: %.2f / 5", analysis.summary().overallScore().getAsDouble())
                    : "No rating answers were submitted", 12);
            page.section("Strengths");
            for (String item : analysis.insights().strengths()) page.line("- " + item, 10);
            if (analysis.insights().strengths().isEmpty()) page.line("Not enough rating evidence to list strengths.", 10);
            page.section("Areas to improve");
            for (String item : analysis.insights().improvementAreas()) page.line("- " + item, 10);
            if (analysis.insights().improvementAreas().isEmpty()) page.line("No low-scoring section was identified.", 10);
        }
    }

    private void chartsPage(PDDocument document, SessionAnalysis analysis) throws IOException {
        try (Page page = new Page(document, "Analysis charts")) {
            page.image(charts.sectionScores(analysis), "section-scores", 45, 450, 500, 257);
            page.image(charts.ratingDistribution(analysis), "rating-distribution", 45, 155, 500, 257);
        }
    }

    private void detailsPages(PDDocument document, SessionAnalysis analysis) throws IOException {
        try (Page page = new Page(document, "Question results")) {
            for (QuestionAnalysisResult question : analysis.questions()) {
                page.section(question.section() + " | " + question.questionType());
                page.line(question.questionText(), 11);
                page.line("Answers: " + question.answerCount(), 10);
                if (question.ratingStatistics().isPresent()) {
                    var stats = question.ratingStatistics().get();
                    page.line(String.format(Locale.ROOT, "Mean %.2f, median %.2f, modes %s",
                            stats.mean(), stats.median(), stats.modes()), 10);
                }
                if (!question.answerDistribution().isEmpty()) page.line("Distribution: " + question.answerDistribution(), 10);
                if (question.commentAnalysis().isPresent()) {
                    var comment = question.commentAnalysis().get();
                    page.line("Comment sentiment (simple word list): " + comment.sentiment(), 10);
                    String words = comment.keywordFrequency().entrySet().stream()
                            .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                                    .thenComparing(Map.Entry.comparingByKey()))
                            .limit(5).map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                            .collect(Collectors.joining(", "));
                    if (!words.isEmpty()) page.line("Frequent words: " + words, 10);
                }
            }
            page.section("Anonymized comments (common identifiers are masked)");
            boolean hasComments = false;
            for (QuestionAnalysisResult question : analysis.questions()) {
                for (String comment : question.textAnswers()) {
                    page.line("- " + comment, 10);
                    hasComments = true;
                }
            }
            if (!hasComments) page.line("No comments were submitted.", 10);
            page.section("Methodology");
            page.line("Rating statistics describe submitted answers. Comment sentiment uses the configured word lists "
                    + "and is a simple guide, not a definitive interpretation. Small groups are withheld using the minimum response threshold.", 10);
        }
    }

    private static final class Page implements AutoCloseable {
        private static final float WIDTH = 505;
        private static final float LEFT = 45;
        private final PDDocument document;
        private final PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        private final PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        private PDPageContentStream stream;
        private float y;

        Page(PDDocument document, String title) throws IOException {
            this.document = document;
            openNextPage();
            line(title, 19);
            y -= 8;
        }

        void line(String value, int size) throws IOException {
            String safe = value == null ? "" : value.replaceAll("[^\\x20-\\x7E]", "?");
            PDType1Font font = size >= 13 ? bold : regular;
            if (safe.isEmpty()) { y -= size + 5; return; }
            while (!safe.isEmpty()) {
                int end = safe.length();
                while (end > 1 && font.getStringWidth(safe.substring(0, end)) * size / 1000 > WIDTH) end--;
                if (end < safe.length()) {
                    int space = safe.lastIndexOf(' ', end);
                    if (space > 0) end = space;
                }
                if (y < 65) openNextPage();
                color(0.12f, 0.19f, 0.30f);
                text(safe.substring(0, end), font, size, LEFT, y);
                y -= size + 7;
                safe = safe.substring(end).stripLeading();
            }
        }

        void section(String title) throws IOException {
            if (y < 110) openNextPage();
            y -= 6;
            fill(0.91f, 0.94f, 0.98f);
            stream.addRect(LEFT, y - 7, WIDTH, 23);
            stream.fill();
            color(0.15f, 0.27f, 0.52f);
            String safe = title.replaceAll("[^\\x20-\\x7E]", "?");
            text(safe, bold, 11, LEFT + 9, y);
            y -= 28;
        }

        void image(byte[] bytes, String name, float x, float bottom, float width, float height) throws IOException {
            stream.drawImage(PDImageXObject.createFromByteArray(document, bytes, name), x, bottom, width, height);
        }

        private void openNextPage() throws IOException {
            if (stream != null) stream.close();
            PDPage next = new PDPage(PDRectangle.A4);
            document.addPage(next);
            stream = new PDPageContentStream(document, next);
            fill(0.10f, 0.17f, 0.32f);
            stream.addRect(0, 786, PDRectangle.A4.getWidth(), 56);
            stream.fill();
            fill(0.10f, 0.53f, 0.55f);
            stream.addRect(0, 782, PDRectangle.A4.getWidth(), 4);
            stream.fill();
            color(1, 1, 1);
            text("Group E", bold, 16, LEFT, 812);
            text("SLIIT Faculty of Engineering", regular, 10, 390, 812);
            fill(0.82f, 0.87f, 0.93f);
            stream.addRect(LEFT, 40, WIDTH, 1);
            stream.fill();
            color(0.31f, 0.38f, 0.48f);
            text("EC2493 | Anonymous feedback", regular, 9, LEFT, 25);
            text("Page " + document.getNumberOfPages(), regular, 9, 510, 25);
            y = 754;
        }

        private void text(String value, PDType1Font font, int size, float x, float baseline) throws IOException {
            stream.beginText();
            stream.setFont(font, size);
            stream.newLineAtOffset(x, baseline);
            stream.showText(value);
            stream.endText();
        }

        private void fill(float r, float g, float b) throws IOException { stream.setNonStrokingColor(r, g, b); }
        private void color(float r, float g, float b) throws IOException { stream.setNonStrokingColor(r, g, b); }
        @Override public void close() throws IOException { if (stream != null) stream.close(); }
    }
}
