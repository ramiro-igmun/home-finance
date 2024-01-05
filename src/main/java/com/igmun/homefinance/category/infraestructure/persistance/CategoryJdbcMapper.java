package com.igmun.homefinance.category.infraestructure.persistance;

import com.igmun.homefinance.category.domain.Category;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class CategoryJdbcMapper {
  CategoryJdbc fromCategory(Category category) {
    return new CategoryJdbc(
      category.getId(),
      category.getTag(),
      category.getColor(),
      category.getParentId(),
      category.getSubCategories().stream()
      .map(subCategory -> new CategoryJdbc(
        subCategory.getId(),
        subCategory.getTag(),
        subCategory.getColor(),
        subCategory.getParentId())
      ).collect(Collectors.toSet()));
  }

  Category toCategory(CategoryJdbc categoryJdbc) {
    return new Category(
      categoryJdbc.getId(),
      categoryJdbc.getTag(),
      categoryJdbc.getColor(),
      categoryJdbc.getSubCategories().stream()
        .map(subCategory -> new Category(
          subCategory.getId(),
          subCategory.getTag(),
          subCategory.getColor(),
          Collections.emptySet(), subCategory.getParentCategoryId()))
        .collect(Collectors.toSet()),
      categoryJdbc.getParentCategoryId());
  }
}
