package com.igmun.homefinance.position.domain;

import com.igmun.homefinance.category.domain.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class Position {
  private Long id;
  private LocalDate date;
  private BigDecimal amount = BigDecimal.ZERO;

  @Setter
  private Category category = Category.fromTag("");
  @Setter
  private Category parentCategory = Category.fromTag("");
  private Type type;
  private String description = "";
  private String account = "";

  public static Position createPosition(LocalDate date, BigDecimal amount, String description, String account) {
    Position position = new Position();
    position.date = date;
    position.amount = amount;
    position.description = description.trim();
    position.type = Type.fromAmount(amount);
    position.account = account;
    return position;
  }

  public Position(Long id, LocalDate date, BigDecimal amount, Category category,
    Category parentCategory, Type type, String description, String account) {
    this.id = id;
    this.date = date;
    this.amount = amount;
    this.category = category;
    this.parentCategory = parentCategory;
    this.type = type;
    this.description = description.trim();
    this.account = account;
  }


  public void unAssignCategory() {
    this.category = new Category(1L, null, null);
  }

  public Category getCategory() {
    return category == null ? Category.fromTag("Others") : category;
  }

  public Category getParentCategory() {
    return parentCategory == null ? Category.fromTag("Others") : parentCategory;
  }

  public enum Type {
    INCOME, EXPENSE;

    public static Type fromAmount(BigDecimal amount) {
      if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        return EXPENSE;
      }
      return INCOME;
    }
  }
}
