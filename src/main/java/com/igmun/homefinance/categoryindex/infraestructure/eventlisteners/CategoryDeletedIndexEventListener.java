package com.igmun.homefinance.categoryindex.infraestructure.eventlisteners;

import com.igmun.homefinance.category.domain.event.CategoryDeletedEvent;
import com.igmun.homefinance.categoryindex.application.DeleteCategoryIndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryDeletedIndexEventListener {

  private final DeleteCategoryIndexService deleteCategoryIndexService;

  @EventListener
  public void onCategoryDeleted(CategoryDeletedEvent categoryDeletedEvent) {
    CategoryDeletedEvent.EventData data = categoryDeletedEvent.getData();
    deleteCategoryIndexService.deleteCategoryIndex(data.categoryId());
  }
}
