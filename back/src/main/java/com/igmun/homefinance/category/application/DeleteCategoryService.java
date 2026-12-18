package com.igmun.homefinance.category.application;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.category.domain.event.CategoryDeletedEvent;
import com.igmun.homefinance.categoryindex.application.DeleteCategoryIndexService;
import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import com.igmun.homefinance.position.application.UnAssignCategoryService;
import com.igmun.homefinance.position.domain.PositionRepository;
import com.igmun.homefinance.shared.event.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteCategoryService {

  private final CategoryRepository categoryRepository;
  private final DomainEventPublisher domainEventPublisher;
  private final DeleteCategoryIndexService deleteCategoryIndexService;
  private final UnAssignCategoryService unAssignCategoryService;

  @Transactional
  public void deleteCategory(String tag) {
    categoryRepository.findByTag(tag).ifPresent(category -> {
      category.getSubCategories().forEach(this::unAssignAndDeleteCategory);
      unAssignAndDeleteCategory(category);
    });
  }

  private void unAssignAndDeleteCategory(Category category) {
    deleteCategoryIndexService.deleteCategoryIndex(category.getId());
    unAssignCategoryService.unAssignCategory(category);
    categoryRepository.delete(category);
    domainEventPublisher.publish(CategoryDeletedEvent.from(category));
  }

}
