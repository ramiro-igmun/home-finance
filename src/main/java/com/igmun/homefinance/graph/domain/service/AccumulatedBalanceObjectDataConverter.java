package com.igmun.homefinance.graph.domain.service;

import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.position.domain.Position;
import org.springframework.stereotype.Service;

import java.util.List;

@Service public class AccumulatedBalanceObjectDataConverter
  extends ObjectDataConverter<AccumulatedBalanceDataExtractor> {

  public AccumulatedBalanceObjectDataConverter(AccumulatedBalanceDataExtractor rawDataExtractor) {
    super(rawDataExtractor);
  }

  @Override public ObjectData getData(List<Position> positions) {
    return new ObjectData(
      super.getData(positions).datasets().stream().map(dataset -> dataset.withType("line"))
        .toList());
  }
}
