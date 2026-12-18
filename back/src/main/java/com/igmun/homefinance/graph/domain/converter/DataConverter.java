package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.graph.domain.RawData;
import com.igmun.homefinance.graph.domain.extractor.RawDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
public abstract class DataConverter<T extends RawDataExtractor> {

  private final T rawDataExtractor;

  public ObjectData getData(List<Position> positions) {
    return rawDataExtractor.getRawData(positions).data().entrySet().stream()
      .reduce(
        ObjectData.empty(),
        objectDataAccumulator(),
        (primitiveData, primitiveData2) -> new ObjectData(
          Stream.concat(primitiveData.datasets().stream(), primitiveData2.datasets().stream())
            .toList()
        )
      );
  }

  private static BiFunction<ObjectData, ? super Map.Entry<RawData.Series, Map<String, Double>>, ObjectData> objectDataAccumulator() {
    return (objectData, entry) -> {
      List<ObjectData.Data> data = entry.getValue().entrySet().stream().map(dataEntry -> new ObjectData.Data(dataEntry.getKey(),
        BigDecimal.valueOf(dataEntry.getValue()))).toList();
      ObjectData.Dataset dataset = new ObjectData.Dataset(
        data,
        StringUtils.hasText(entry.getKey().label()) ? entry.getKey().label() : "OTHERS",
        entry.getKey().classifier(),
        "bar",
        entry.getKey().properties().get("color"));
      return objectData.addDataSet(dataset);
    };
  }
}
