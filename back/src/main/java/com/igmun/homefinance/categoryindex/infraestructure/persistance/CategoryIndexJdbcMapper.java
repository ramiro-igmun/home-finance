package com.igmun.homefinance.categoryindex.infraestructure.persistance;

import com.igmun.homefinance.categoryindex.domain.CategoryIndex;
import org.springframework.stereotype.Component;

@Component
public class CategoryIndexJdbcMapper {
  public CategoryIndexJdbc toJdbc(CategoryIndex categoryIndex) {
    return new CategoryIndexJdbc(categoryIndex.id(), categoryIndex.description(), categoryIndex.categoryId());
  }

  public CategoryIndex toDomain(CategoryIndexJdbc categoryIndexJdbc) {
    return new CategoryIndex(categoryIndexJdbc.getId(), categoryIndexJdbc.getDescription(), categoryIndexJdbc.getCategoryId());
  }
}
