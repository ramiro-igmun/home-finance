package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.graph.domain.extractor.DailyBalanceDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DailyBalanceDataConverter extends DataConverter<DailyBalanceDataExtractor> {

  public DailyBalanceDataConverter(DailyBalanceDataExtractor rawDataExtractor) {
    super(rawDataExtractor);
  }

  @Override
  public ObjectData getData(List<Position> positions) {
    return super.getData(positions);
  }
}
