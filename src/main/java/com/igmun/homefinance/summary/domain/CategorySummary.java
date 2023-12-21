package com.igmun.homefinance.summary.domain;

import com.igmun.homefinance.category.domain.Category;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class CategorySummary {
  private Category category;
  private BigDecimal total;
  private BigDecimal monthlyAverage;
}
