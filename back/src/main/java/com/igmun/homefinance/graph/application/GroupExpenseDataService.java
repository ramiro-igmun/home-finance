package com.igmun.homefinance.graph.application;

import com.igmun.homefinance.graph.domain.converter.GroupExpenseDataConverter;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupExpenseDataService {

  private final GroupExpenseDataConverter groupExpenseDataConverter;
  private final PositionRepository positionRepository;

  public Object getData(LocalDate beginDate, LocalDate endDate, List<String> exclusions) {
    List<Position> positions = positionRepository.findByDateBetweenExcluding(beginDate, endDate, exclusions);
    return groupExpenseDataConverter.getData(positions);
  }
}
