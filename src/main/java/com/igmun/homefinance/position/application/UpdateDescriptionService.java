package com.igmun.homefinance.position.application;

import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UpdateDescriptionService {
  private final PositionRepository positionRepository;

  public void updateDescription(Long id, String newDescription) {
    Position position = positionRepository.findById(id)
      .orElseThrow(() -> new NoSuchElementException("Position not found with id: " + id));
    
    Position updatedPosition = new Position(
      position.getId(),
      position.getDate(),
      position.getAmount(),
      position.getCategory(),
      position.getParentCategory(),
      position.getType(),
      newDescription,
      position.getAccountId()
    );
    positionRepository.save(updatedPosition);
  }
}
