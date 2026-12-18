package com.igmun.homefinance.categoryindex.infrastructure.persistence;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Table("CATEGORY_INDEX")
@RequiredArgsConstructor
public class CategoryIndexJdbc {
  @Id
  private final Long id;
  private final String description;
  private final Long categoryId;
}
