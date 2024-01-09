package com.igmun.homefinance.categoryindex.infraestructure.persistance;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface CategoryIndexJdbcRepository extends CrudRepository<CategoryIndexJdbc, Long> {
  Optional<CategoryIndexJdbc> findByDescription(String description);

  void deleteByCategoryId(Long categoryId);
}
