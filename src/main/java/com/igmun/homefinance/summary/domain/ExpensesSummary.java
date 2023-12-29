package com.igmun.homefinance.summary.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ExpensesSummary {
  private final LocalDate start;
  private final LocalDate end;
  private final BigDecimal total;
  private final BigDecimal monthlyAverage;
  private final List<GroupSummary> groups;
}
