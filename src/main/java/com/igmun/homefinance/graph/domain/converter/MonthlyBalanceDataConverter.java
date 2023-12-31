package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.graph.domain.extractor.MonthlyBalanceDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MonthlyBalanceDataConverter extends DataConverter<MonthlyBalanceDataExtractor> {

  public MonthlyBalanceDataConverter(MonthlyBalanceDataExtractor rawDataExtractor) {
    super(rawDataExtractor);
  }

  @Override
  public ObjectData getData(List<Position> positions) {
    return super.getData(positions);
  }
}
