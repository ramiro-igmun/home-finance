package com.igmun.homefinance.categoryindex.application;

import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteCategoryIndexService {
  private final CategoryIndexRepository categoryIndexRepository;

  public void deleteCategoryIndex(Long categoryId) {
    categoryIndexRepository.deleteByCategoryId(categoryId);
  }
}
