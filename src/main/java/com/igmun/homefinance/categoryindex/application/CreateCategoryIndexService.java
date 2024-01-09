package com.igmun.homefinance.categoryindex.application;

import com.igmun.homefinance.categoryindex.domain.CategoryIndex;
import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateCategoryIndexService {

  private final CategoryIndexRepository categoryIndexRepository;

  public void createCategoryIndex(Long categoryId, String description) {

    CategoryIndex categoryIndex = categoryIndexRepository.findByDescription(description)
      .map(index -> new CategoryIndex(index.id(), description, categoryId))
      .orElse(new CategoryIndex(description, categoryId));

    categoryIndexRepository.save(categoryIndex);
  }
}
