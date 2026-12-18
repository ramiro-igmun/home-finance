package com.igmun.homefinance.position.infrastructure.persistance;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.position.domain.Position;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PositionJdbcMapper {

  private final CategoryRepository categoryRepository;

  public PositionJdbc fromPosition(Position position) {
    return new PositionJdbc(position.getId(), position.getDate(), position.getAmount(),
      position.getCategory().getId(), position.getType(), position.getDescription(), position.getAccountId());
  }

  public Position toPosition(PositionJdbc positionJdbc) {
    if (positionJdbc.getCategoryId() == null) {
      return new Position(positionJdbc.getId(), positionJdbc.getDate(), positionJdbc.getAmount(),
        null, null, positionJdbc.getType(), positionJdbc.getDescription(), positionJdbc.getAccountId());
    }
    Category category = categoryRepository.findById(positionJdbc.getCategoryId())
      .orElseThrow(() -> new NoSuchElementException("Category not found"));
    return new Position(positionJdbc.getId(), positionJdbc.getDate(), positionJdbc.getAmount(),
      category, getParentCategory(category), positionJdbc.getType(), positionJdbc.getDescription(), positionJdbc.getAccountId());
  }

  private Category getParentCategory(Category category) {
    return category == null ?
      null :
      categoryRepository.findById(category.getParentId())
        .orElseThrow(() -> new NoSuchElementException("Parent category not found"));
  }
}
