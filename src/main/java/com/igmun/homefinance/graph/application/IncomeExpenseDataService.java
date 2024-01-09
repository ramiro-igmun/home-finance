package com.igmun.homefinance.graph.application;

import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.graph.domain.converter.AccumulatedBalanceDataConverter;
import com.igmun.homefinance.graph.domain.converter.MonthlyBalanceDataConverter;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeExpenseDataService {

  private final PositionRepository positionRepository;
  private final MonthlyBalanceDataConverter monthlyBalanceObjectDataConverter;
  private final AccumulatedBalanceDataConverter accumulatedBalanceObjectDataConverter;

  public ObjectData getData(LocalDate begin, LocalDate end, List<String> exclusions) {
    List<Position> positions = positionRepository.findByDateBetweenExcluding(begin, end, exclusions);
    return monthlyBalanceObjectDataConverter.getData(positions).addDatasets(
      accumulatedBalanceObjectDataConverter.getData(positions).datasets());
  }
}
