package com.igmun.homefinance.summary.application;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import com.igmun.homefinance.summary.domain.CategorySummary;
import com.igmun.homefinance.summary.domain.ExpensesSummary;
import com.igmun.homefinance.summary.domain.GroupSummary;
import java.util.stream.Collector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseSummaryService {

  private final PositionRepository positionRepository;

  public ExpensesSummary expensesSummary(LocalDate start, LocalDate end) {
    List<Position> positions = positionRepository.findByDateBetween(start, end);
    Map<Category, BigDecimal> groupMonthlyAverage = getGroupMonthlyAverage(positions);
    Map<Category, Map<Category, BigDecimal>> categoryMonthlyAverage = getCategoryMonthlyAverage(positions);
    Map<Category, BigDecimal> totalByGroup = getTotal(positions, Position::getParentCategory);
    Map<Category, BigDecimal> totalByCategory = getTotal(positions, Position::getCategory);
    return ExpensesSummary.builder()
      .start(start)
      .end(end)
      .groups(categoryMonthlyAverage.entrySet().stream()
        .map(group -> GroupSummary.builder()
          .group(group.getKey())
          .total(totalByGroup.get(group.getKey()))
          .monthlyAverage(groupMonthlyAverage.get(group.getKey()))
          .categories(
            group.getValue().entrySet().stream()
              .map(category -> CategorySummary.builder()
                .category(category.getKey())
                .total(totalByCategory.get(category.getKey()))
                .monthlyAverage(category.getValue())
                .build())
              .toList())
          .build())
        .toList()
      ).build();
  }

  private Map<Category, BigDecimal> getTotal(List<Position> positions, Function<Position, Category> groupingFunction) {
    return positions.stream()
      .collect(Collectors.groupingBy(groupingFunction,
        Collectors.reducing(BigDecimal.ZERO, Position::getAmount, BigDecimal::add)
      ));
  }

  private Map<Category, BigDecimal> getGroupMonthlyAverage(List<Position> positions) {
    return positions.stream()
      .collect(getPositionMapCollector(Position::getParentCategory));
  }

  private Map<Category, Map<Category, BigDecimal>> getCategoryMonthlyAverage(List<Position> positions) {
    return positions.stream()
      .collect(Collectors.groupingBy(Position::getParentCategory, getPositionMapCollector(Position::getCategory)));
  }

  private static Collector<Position, ?, Map<Category, BigDecimal>> getPositionMapCollector(
    Function<Position, Category> groupingFunction) {
    return Collectors.groupingBy(groupingFunction,
      Collectors.collectingAndThen(
        Collectors.groupingBy(position -> YearMonth.from(position.getDate()),
          Collectors.summingDouble(position -> position.getAmount().doubleValue())),
        monthlyTotals -> BigDecimal.valueOf(
          monthlyTotals.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0))
        .setScale(2, RoundingMode.DOWN)
      ));
  }
}
