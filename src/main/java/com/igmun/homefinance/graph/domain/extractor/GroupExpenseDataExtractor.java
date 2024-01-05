package com.igmun.homefinance.graph.domain.extractor;

import com.igmun.homefinance.graph.domain.RawData;
import com.igmun.homefinance.position.domain.Position;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class GroupExpenseDataExtractor implements RawDataExtractor {
  @Override
  public RawData extractData(List<Position> positions) {
    Map<String, Double> groups = positions.stream()
      .filter(position -> Position.Type.EXPENSE == position.getType())
      .collect(Collectors.groupingBy(position -> position.getParentCategory().getTag(),
        Collectors.summingDouble(position -> position.getAmount().doubleValue())));
    return new RawData(Map.of(new RawData.Series(""), groups));
  }
}
