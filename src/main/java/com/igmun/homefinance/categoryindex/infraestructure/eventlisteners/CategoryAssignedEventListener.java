package com.igmun.homefinance.categoryindex.infraestructure.eventlisteners;

import com.igmun.homefinance.category.application.CreateCategoryService;
import com.igmun.homefinance.categoryindex.application.CreateCategoryIndexService;
import com.igmun.homefinance.position.domain.event.CategoryAssignedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryAssignedEventListener {

  private final CreateCategoryIndexService createCategoryIndexService;

  @EventListener
  public void categoryAssigned(CategoryAssignedEvent categoryAssignedEvent) {
    CategoryAssignedEvent.Data data = categoryAssignedEvent.getData();
    createCategoryIndexService.createCategoryIndex(data.categoryId(), data.description());
  }
}
