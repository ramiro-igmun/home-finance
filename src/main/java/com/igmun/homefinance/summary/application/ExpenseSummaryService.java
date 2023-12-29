package com.igmun.homefinance.summary.application;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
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
  private final CategoryRepository categoryRepository;

  public ExpensesSummary expensesSummary(LocalDate start, LocalDate end) {
    Map<String, String> categoryColorMap = categoryRepository.getAll().stream()
      .collect(Collectors.toMap(Category::getTag, Category::getColor));
    List<Position> positions = positionRepository.findByDateBetween(start, end).stream()
      .filter(position -> Position.Type.EXPENSE == position.getType())
      .toList();
    BigDecimal totalMonthlyAverage = positions.stream().collect(monthlyAverageCollector());
    BigDecimal total = positions.stream().collect(totalCollector());
    Map<Category, BigDecimal> groupMonthlyAverage = getGroupMonthlyAverage(positions);
    Map<Category, Map<Category, BigDecimal>> categoryMonthlyAverage = getCategoryMonthlyAverage(positions);
    Map<Category, BigDecimal> totalByGroup = getTotal(positions, Position::getParentCategory);
    Map<Category, BigDecimal> totalByCategory = getTotal(positions, Position::getCategory);
    return ExpensesSummary.builder()
      .start(start)
      .end(end)
      .total(total)
      .monthlyAverage(totalMonthlyAverage)
      .groups(categoryMonthlyAverage.entrySet().stream()
        .map(group -> GroupSummary.builder()
          .group(new Category(group.getKey().getTag(), categoryColorMap.get(group.getKey().getTag())))
          .total(totalByGroup.get(group.getKey()))
          .monthlyAverage(groupMonthlyAverage.get(group.getKey()))
          .categories(
            group.getValue().entrySet().stream()
              .map(category -> CategorySummary.builder()
                .category(new Category(category.getKey().getTag(), categoryColorMap.get(category.getKey().getTag())))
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
      .collect(Collectors.groupingBy(groupingFunction, totalCollector()
      ));
  }

  private static Collector<Position, ?, BigDecimal> totalCollector() {
    return Collectors.reducing(BigDecimal.ZERO, Position::getAmount, BigDecimal::add);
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
    return Collectors.groupingBy(groupingFunction, monthlyAverageCollector());
  }

  private static Collector<Position, ?, BigDecimal> monthlyAverageCollector() {
    return Collectors.collectingAndThen(
      Collectors.groupingBy(position -> YearMonth.from(position.getDate()),
        Collectors.summingDouble(position -> position.getAmount().doubleValue())),
      monthlyTotals -> BigDecimal.valueOf(
          monthlyTotals.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0))
        .setScale(2, RoundingMode.DOWN));
  }
}
