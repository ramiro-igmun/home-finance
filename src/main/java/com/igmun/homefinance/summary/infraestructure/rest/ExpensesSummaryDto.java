package com.igmun.homefinance.summary.infraestructure.rest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class ExpensesSummaryDto {
  private LocalDate start;
  private LocalDate end;
  private BigDecimal total;
  private BigDecimal monthlyAverage;
  private List<GroupSummaryDto> groups;


  @Data
  public static class GroupSummaryDto {
    private CategoryDto group;
    private BigDecimal total;
    private BigDecimal monthlyAverage;
    private List<CategorySummaryDto> categories;
  }


  @Data
  public static class CategorySummaryDto {
    private CategoryDto category;
    private BigDecimal total;
    private BigDecimal monthlyAverage;
  }


  @Data
  public static class CategoryDto {
    private String tag;
    private String color;
  }
}
