package com.sliit.feedback.report;

import com.sliit.feedback.analysis.QuestionAnalysisResult;
import com.sliit.feedback.analysis.SessionAnalysis;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Creates PNG charts that can be embedded in the feedback PDF. */
@Component
public class ChartBuilder {
    /** Creates a builder for the two report charts. */
    public ChartBuilder() {
    }

    /** Builds a bar chart of average ratings by section.
     * @param analysis analysis results for a closed session
     * @return PNG bytes for the section-score chart
     */
    public byte[] sectionScores(SessionAnalysis analysis) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        analysis.summary().sectionScores().forEach((section, score) -> dataset.addValue(score, "Average / 5", section));
        JFreeChart chart = ChartFactory.createBarChart("Average score by section", "Section", "Average (1-5)", dataset);
        chart.getCategoryPlot().getRangeAxis().setRange(0, 5);
        return png(chart);
    }

    /** Builds a chart with total counts for rating values 1 through 5.
     * @param analysis analysis results for a closed session
     * @return PNG bytes for the rating-distribution chart
     */
    public byte[] ratingDistribution(SessionAnalysis analysis) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int rating = 1; rating <= 5; rating++) {
            long count = 0;
            for (QuestionAnalysisResult question : analysis.questions()) {
                count += question.answerDistribution().getOrDefault(Integer.toString(rating), 0L);
            }
            dataset.addValue(count, "Answers", Integer.toString(rating));
        }
        return png(ChartFactory.createBarChart("Rating distribution", "Rating", "Number of answers", dataset));
    }

    private byte[] png(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        chart.getTitle().setPaint(new Color(26, 43, 79));
        chart.getCategoryPlot().setBackgroundPaint(new Color(246, 248, 252));
        chart.getCategoryPlot().setOutlineVisible(false);
        chart.getCategoryPlot().setRangeGridlinePaint(new Color(216, 225, 237));
        chart.getCategoryPlot().getRenderer().setSeriesPaint(0, new Color(46, 107, 170));
        chart.getCategoryPlot().getDomainAxis().setLabelFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        chart.getCategoryPlot().getRangeAxis().setLabelFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ChartUtils.writeChartAsPNG(output, chart, 700, 360);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create report chart", exception);
        }
    }
}
