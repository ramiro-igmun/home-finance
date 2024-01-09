package com.igmun.homefinance.summary.application;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryMap;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import com.igmun.homefinance.summary.domain.CategorySummary;
import com.igmun.homefinance.summary.domain.ExpensesSummary;
import com.igmun.homefinance.summary.domain.GroupSummary;
import com.igmun.homefinance.summary.domain.MonthlySummary;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MonthlySummaryService {

  private final PositionRepository positionRepository;

  public MonthlySummary monthlySummary(int year, List<String> exclusions) {
    LocalDate start = Year.of(year).atDay(1);
    LocalDate end = Year.of(year).atMonth(12).atEndOfMonth();
    List<Position> positions = positionRepository.findByDateBetweenExcluding(start, end, exclusions).stream()
      .filter(position -> position.getType() == Position.Type.EXPENSE)
      .toList();
    return MonthlySummary.builder()
      .year(year)
      .summary(
        Stream.concat(positions.stream().collect(Collectors.groupingBy(Position::getParentCategory)).entrySet()
              .stream().flatMap(entry -> groupSummary(entry.getKey(), entry.getValue()).stream()),
            Stream.of(monthlySummary(Category.fromTag("Total"), positions)))
          .toList()
      ).build();
  }

  private List<MonthlySummary.CategorySummary> groupSummary(Category group, List<Position> positions) {
    return Stream.concat(
      Stream.of(monthlySummary(group, positions)),
      group.getSubCategories().stream().map(subCategory -> monthlySummary(
        subCategory,
        positions.stream().filter(position -> position.getCategory().equals(subCategory)).toList()
      ))).toList();
  }

  private MonthlySummary.CategorySummary monthlySummary(Category category, List<Position> positions) {
    Map<Month, BigDecimal> monthlyTotal = getMonthlyTotal(positions);
    return MonthlySummary.CategorySummary.builder()
      .category(category.getTag())
      .color(category.getColor())
      .isGroup(category.isGroup())
      .january(monthlyTotal.getOrDefault(Month.JANUARY, BigDecimal.ZERO))
      .february(monthlyTotal.getOrDefault(Month.FEBRUARY, BigDecimal.ZERO))
      .march(monthlyTotal.getOrDefault(Month.MARCH, BigDecimal.ZERO))
      .april(monthlyTotal.getOrDefault(Month.APRIL, BigDecimal.ZERO))
      .may(monthlyTotal.getOrDefault(Month.MAY, BigDecimal.ZERO))
      .june(monthlyTotal.getOrDefault(Month.JUNE, BigDecimal.ZERO))
      .july(monthlyTotal.getOrDefault(Month.JULY, BigDecimal.ZERO))
      .august(monthlyTotal.getOrDefault(Month.AUGUST, BigDecimal.ZERO))
      .september(monthlyTotal.getOrDefault(Month.SEPTEMBER, BigDecimal.ZERO))
      .october(monthlyTotal.getOrDefault(Month.OCTOBER, BigDecimal.ZERO))
      .november(monthlyTotal.getOrDefault(Month.NOVEMBER, BigDecimal.ZERO))
      .december(monthlyTotal.getOrDefault(Month.DECEMBER, BigDecimal.ZERO))
      .monthlyAverage(monthlyTotal.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add)
        .divide(BigDecimal.valueOf(monthlyTotal.isEmpty() ? 1 : monthlyTotal.size()), 2, RoundingMode.DOWN))
      .total(monthlyTotal.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add))
      .build();
  }

  private Map<Month, BigDecimal> getMonthlyTotal(List<Position> positions) {
    return positions.stream()
      .collect(Collectors.groupingBy(position -> YearMonth.from(position.getDate()).getMonth(),
        Collectors.reducing(BigDecimal.ZERO, Position::getAmount, BigDecimal::add)));
  }
}
