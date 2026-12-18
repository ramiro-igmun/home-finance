package com.igmun.homefinance.graph.domain.extractor;

import com.igmun.homefinance.graph.domain.RawData;
import com.igmun.homefinance.position.domain.Position;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@FunctionalInterface
public interface RawDataExtractor {

  default RawData getRawData(List<Position> positions) {
    return extractData(completeYearPositions(positions));
  }

  RawData extractData(List<Position> positions);

  default List<Position> completeYearPositions(List<Position> positions) {
    List<Month> existingMonths = getExistingMonths(positions);
    List<Position> completePositions = new ArrayList<>(positions);
    int year = getYear(positions);
    for (Month month : Month.values()) {
      if (!existingMonths.contains(month)) {
        completePositions.add(Position.createPosition(LocalDate.of(year, month, 1), BigDecimal.ZERO, "", null));
      }
    }
    return completePositions;
  }

  private List<Month> getExistingMonths(List<Position> positions) {
    return positions.stream()
      .map(Position::getDate)
      .map(LocalDate::getMonth)
      .distinct()
      .collect(Collectors.toList());
  }

  private int getYear(List<Position> positions) {
    return positions.stream()
      .map(Position::getDate)
      .map(LocalDate::getYear)
      .findFirst()
      .orElseThrow();
  }
}
