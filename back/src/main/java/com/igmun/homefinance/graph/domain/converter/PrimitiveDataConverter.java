package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.graph.domain.PrimitiveData;
import com.igmun.homefinance.graph.domain.RawData;
import com.igmun.homefinance.graph.domain.extractor.RawDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Stream;

@RequiredArgsConstructor
public abstract class PrimitiveDataConverter<T extends RawDataExtractor> {

  private final T rawDataExtractor;

  public PrimitiveData getData(List<Position> positions) {
    return rawDataExtractor.extractData(positions).data().entrySet().stream()
      .reduce(
        PrimitiveData.empty(),
        primitiveDataAccumulator(),
        (primitiveData, primitiveData2) -> new PrimitiveData(
          Stream.concat(primitiveData.datasets().stream(), primitiveData2.datasets().stream()).toList(),
          primitiveData.labels()
        )
      );
  }

  private static BiFunction<PrimitiveData, ? super Map.Entry<RawData.Series, Map<String, Double>>, PrimitiveData> primitiveDataAccumulator() {
    return (primitiveData, entry) -> {
      List<String> dataLabels = new ArrayList<>(entry.getValue().keySet());
      dataLabels.addAll(primitiveData.labels());
      String datasetLabel = entry.getKey().label();
      List<BigDecimal> data = entry.getValue().values().stream().map(value -> BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)).toList();
      PrimitiveData.Dataset dataset = new PrimitiveData.Dataset(data, datasetLabel);
      List<PrimitiveData.Dataset> datasets = Stream.concat(primitiveData.datasets().stream(), Stream.of(dataset)).toList();
      return new PrimitiveData(datasets, dataLabels);
    };
  }
}
