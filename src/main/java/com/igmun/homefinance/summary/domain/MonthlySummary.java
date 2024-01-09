package com.igmun.homefinance.summary.domain;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public final class MonthlySummary {
  private final int year;
  private final List<CategorySummary> summary;


  @Builder
  public record CategorySummary(
    boolean isGroup,
    String category,
    String color,
    BigDecimal january,
    BigDecimal february,
    BigDecimal march,
    BigDecimal april,
    BigDecimal may,
    BigDecimal june,
    BigDecimal july,
    BigDecimal august,
    BigDecimal september,
    BigDecimal october,
    BigDecimal november,
    BigDecimal december,
    BigDecimal monthlyAverage,
    BigDecimal total
  ) {
  }
}
