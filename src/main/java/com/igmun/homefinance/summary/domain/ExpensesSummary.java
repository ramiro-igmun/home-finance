package com.igmun.homefinance.summary.domain;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ExpensesSummary {
  private final LocalDate start;
  private final LocalDate end;
  private final List<GroupSummary> groups;
}
