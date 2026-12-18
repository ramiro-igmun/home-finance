package com.igmun.homefinance.category.domain;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
public class CategoryMap {

  private final CategoryRepository categoryRepository;
  private final Map<Long, Category> categoryMap;

  public CategoryMap(CategoryRepository categoryRepository) {
    this.categoryRepository = categoryRepository;
    this.categoryMap = categoryMap();
  }

  private Map<Long, Category> categoryMap() {
    return categoryRepository.getAll().stream()
      .collect(Collectors.toMap(Category::getId, Function.identity()));
  }

  public List<Category> getAll() {
    return categoryMap.values().stream().toList();
  }

  public Category get(Long id) {
    return categoryMap.get(id);
  }
}
