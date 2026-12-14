package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Strategy that converts rating answers into hand-calculated statistics. */
@Service
public class RatingAnalysis implements QuestionAnalysisStrategy {
    private final StatisticsCalculator calculator;

    /** Creates the rating strategy with the shared statistics calculator.
     * @param calculator calculator used for rating summaries
     */
    public RatingAnalysis(StatisticsCalculator calculator) { this.calculator = calculator; }

    @Override
    public boolean supports(Question question) { return question instanceof RatingQuestion; }

    @Override
    public QuestionAnalysisResult analyze(QuestionAnalysisInput input) {
        if (!supports(input.question())) throw new ValidationException("Rating analysis needs a rating question");
        List<Integer> ratings = input.answers().stream().filter(value -> value != null && !value.isBlank())
                .map(value -> {
                    try { return Integer.parseInt(value.trim()); }
                    catch (NumberFormatException exception) { throw new ValidationException("Stored rating is invalid"); }
                }).toList();
        if (ratings.stream().anyMatch(value -> value < 1 || value > 5)) {
            throw new ValidationException("Stored rating must be from 1 to 5");
        }
        Optional<RatingStatistics> statistics = ratings.isEmpty() ? Optional.empty()
                : Optional.of(calculator.calculate(ratings));
        var distribution = new LinkedHashMap<String, Long>();
        for (int rating = 1; rating <= 5; rating++) {
            long count = statistics.isPresent() ? statistics.get().distribution().get(rating) : 0L;
            distribution.put(Integer.toString(rating), count);
        }
        return new QuestionAnalysisResult(input.question().getId(), input.question().getText(), input.question().getSection(),
                input.question().getType(), ratings.size(), statistics, distribution, List.of());
    }
}
