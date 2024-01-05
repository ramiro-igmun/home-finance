package com.igmun.homefinance.position.infrastructure.persistance;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryMap;
import com.igmun.homefinance.position.domain.Position;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class PositionJdbcMapper {

  private final CategoryMap categoryMap;

  public PositionJdbc fromPosition(Position position) {
    return new PositionJdbc(position.getId(), position.getDate(), position.getAmount(),
      position.getCategory().getId(), position.getType(), position.getDescription());
  }

  public Position toPosition(PositionJdbc positionJdbc) {
    Category category = categoryMap.get(positionJdbc.getCategoryId());
    return new Position(positionJdbc.getId(), positionJdbc.getDate(), positionJdbc.getAmount(),
      category,
      getParentCategory(category),
      positionJdbc.getType(),
      positionJdbc.getDescription());
  }

  private Category getParentCategory(Category category) {
    return category == null ? null : categoryMap.get(category.getParentId());
  }
}
