package com.igmun.homefinance.categoryindex.infraestructure.persistance;

import com.igmun.homefinance.categoryindex.domain.CategoryIndex;
import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CategoryIndexJdbcRepositoryAdapter implements CategoryIndexRepository {
  private final CategoryIndexJdbcRepository categoryIndexJdbcRepository;
  private final CategoryIndexJdbcMapper mapper;

  @Override
  public void save(CategoryIndex categoryIndex) {
    categoryIndexJdbcRepository.save(mapper.toJdbc(categoryIndex));
  }

  @Override
  public Optional<CategoryIndex> findByDescription(String description) {
    return categoryIndexJdbcRepository.findByDescription(description).map(mapper::toDomain);
  }

  @Override
  public void deleteByCategoryId(Long categoryId) {
    categoryIndexJdbcRepository.deleteByCategoryId(categoryId);
  }
}
