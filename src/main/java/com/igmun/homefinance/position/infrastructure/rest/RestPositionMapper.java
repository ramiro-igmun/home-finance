package com.igmun.homefinance.position.infrastructure.rest;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.position.domain.Position;
import java.util.Optional;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;

@Component
public class RestPositionMapper {

  public RestPositionDto fromPosition(Position position) {
    return new RestPositionDto(position.getDate(),
      position.getAmount().setScale(2, RoundingMode.DOWN).toPlainString(),
      position.getParentCategory().getTag(),
      position.getCategory().getTag(),
      position.getType().toString(),
      position.getDescription());
  }
}
