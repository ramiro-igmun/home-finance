package com.igmun.homefinance.categoryindex.domain;

import java.util.Optional;

public interface CategoryIndexRepository {
  void save(CategoryIndex categoryIndex);
  Optional<CategoryIndex> findByDescription(String description);

  void deleteByCategoryId(Long categoryId);
}
