package com.sliit.feedback.analysis;

import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatisticsCalculatorTest {
    private final StatisticsCalculator calculator = new StatisticsCalculator();

    @Test
    void calculatesHandWrittenSummaryForRatings() {
        RatingStatistics statistics = calculator.calculate(List.of(1, 2, 2, 3, 5));

        assertEquals(5, statistics.count());
        assertEquals(2.6, statistics.mean(), 0.0001);
        assertEquals(2.0, statistics.median(), 0.0001);
        assertEquals(List.of(2), statistics.modes());
        assertEquals(Math.sqrt(1.84), statistics.standardDeviation(), 0.0001);
        assertEquals(1L, statistics.distribution().get(1));
        assertEquals(2L, statistics.distribution().get(2));
        assertEquals(0L, statistics.distribution().get(4));
    }

    @Test
    void evenCountsUseMiddleAverageAndReturnAllTiedModes() {
        RatingStatistics statistics = calculator.calculate(List.of(4, 2, 4, 2));
        assertEquals(3.0, statistics.median(), 0.0001);
        assertEquals(List.of(2, 4), statistics.modes());
    }

    @Test
    void rejectsEmptyNullAndOutOfRangeRatings() {
        assertThrows(ValidationException.class, () -> calculator.calculate(List.of()));
        assertThrows(ValidationException.class, () -> calculator.calculate(null));
        assertThrows(ValidationException.class, () -> calculator.calculate(List.of(1, 6)));
        assertThrows(ValidationException.class, () -> calculator.calculate(java.util.Arrays.asList(1, null)));
    }
}
