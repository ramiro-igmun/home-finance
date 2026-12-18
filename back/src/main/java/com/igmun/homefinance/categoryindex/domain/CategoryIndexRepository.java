package com.igmun.homefinance.categoryindex.domain;

import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryIndexRepository {
  void save(CategoryIndex categoryIndex);
  Optional<CategoryIndex> findByDescription(String description);

  void deleteByCategoryId (Long categoryId);
}
