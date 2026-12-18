package com.igmun.homefinance.categoryindex.infraestructure.persistance;

import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface CategoryIndexJdbcRepository extends CrudRepository<CategoryIndexJdbc, Long> {
  Optional<CategoryIndexJdbc> findByDescription(String description);

  @Modifying
  @Query("DELETE FROM category_index WHERE category_id = :categoryId")
  void deleteByCategoryId(@Param("categoryId") Long categoryId);
}
