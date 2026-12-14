package com.sliit.feedback.analysis;

import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Calculates rating statistics with hand-written arithmetic and no analysis library. */
@Service
public class StatisticsCalculator {

    /** Creates the stateless statistics calculator. */
    public StatisticsCalculator() { }

    /** Calculates count, mean, median, all modes, population deviation, and 1-to-5 distribution.
     * @param ratings submitted rating values
     * @return calculated statistics
     */
    public RatingStatistics calculate(Collection<Integer> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            throw new ValidationException("At least one rating is required");
        }
        List<Integer> values = new ArrayList<>(ratings.size());
        for (Integer rating : ratings) {
            if (rating == null || rating < 1 || rating > 5) {
                throw new ValidationException("Ratings must be whole numbers from 1 to 5");
            }
            values.add(rating);
        }
        values.sort(Comparator.naturalOrder());

        double sum = 0;
        Map<Integer, Long> distribution = new LinkedHashMap<>();
        for (int rating = 1; rating <= 5; rating++) distribution.put(rating, 0L);
        for (int rating : values) {
            sum += rating;
            distribution.put(rating, distribution.get(rating) + 1);
        }
        double mean = sum / values.size();
        int middle = values.size() / 2;
        double median = values.size() % 2 == 1 ? values.get(middle)
                : (values.get(middle - 1) + values.get(middle)) / 2.0;

        long highestFrequency = distribution.values().stream().max(Long::compareTo).orElse(0L);
        List<Integer> modes = distribution.entrySet().stream()
                .filter(entry -> entry.getValue() == highestFrequency)
                .map(Map.Entry::getKey).toList();
        double squaredDifferenceSum = 0;
        for (int rating : values) {
            double difference = rating - mean;
            squaredDifferenceSum += difference * difference;
        }
        double populationDeviation = Math.sqrt(squaredDifferenceSum / values.size());

        return new RatingStatistics(values.size(), mean, median, modes, populationDeviation, distribution);
    }
}
