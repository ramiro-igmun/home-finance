package com.igmun.homefinance.summary.domain;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record IncomeExpenseSummary(int year, List<Summary> summary) {

  @Builder
  public record Summary(
    String type,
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
    public Summary addSummary(Summary summary) {
      return Summary.builder()
        .type("Total")
        .color("#CE801F")
        .january(january.add(summary.january))
        .february(february.add(summary.february))
        .march(march.add(summary.march))
        .april(april.add(summary.april))
        .may(may.add(summary.may))
        .june(june.add(summary.june))
        .july(july.add(summary.july))
        .august(august.add(summary.august))
        .september(september.add(summary.september))
        .october(october.add(summary.october))
        .november(november.add(summary.november))
        .december(december.add(summary.december))
        .monthlyAverage(monthlyAverage.add(summary.monthlyAverage))
        .total(total.add(summary.total))
        .build();
    }

    public static Summary empty() {
      return Summary.builder()
        .type("empty")
        .color("grey")
        .january(BigDecimal.ZERO)
        .february(BigDecimal.ZERO)
        .march(BigDecimal.ZERO)
        .april(BigDecimal.ZERO)
        .may(BigDecimal.ZERO)
        .june(BigDecimal.ZERO)
        .july(BigDecimal.ZERO)
        .august(BigDecimal.ZERO)
        .september(BigDecimal.ZERO)
        .october(BigDecimal.ZERO)
        .november(BigDecimal.ZERO)
        .december(BigDecimal.ZERO)
        .monthlyAverage(BigDecimal.ZERO)
        .total(BigDecimal.ZERO)
        .build();
    }
  }

}
