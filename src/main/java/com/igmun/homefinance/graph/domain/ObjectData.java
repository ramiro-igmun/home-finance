package com.igmun.homefinance.graph.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ObjectData(List<Dataset> datasets) {

  public record Dataset(List<Data> data, String label, @JsonIgnore String classifier, String type,
                        String backgroundColor) implements Comparable<Dataset> {

    public Dataset(List<Data> data, String label) {
      this(data, label, label, "bar", null);
    }

    public Dataset withColor(String color) {
      return new Dataset(data, label, label, type, color);
    }

    public Dataset withType(String type) {
      return new Dataset(data, label, label, type, backgroundColor);
    }

    @Override
    public int compareTo(Dataset o) {
      return classifier.compareTo(o.classifier);
    }
  }

  public static ObjectData empty() {
    return new ObjectData(Collections.emptyList());
  }

  public ObjectData addDataSet(Dataset dataset) {
    List<Dataset> newDatasets = Stream.concat(datasets.stream(), Stream.of(dataset))
      .sorted()
      .toList();
    return new ObjectData(newDatasets);
  }

  public ObjectData addDatasets(List<Dataset> datasets) {
    List<Dataset> newDatasets = Stream.concat(this.datasets.stream(), datasets.stream()).toList();
    return new ObjectData(newDatasets);
  }

  public record Data(String x, BigDecimal y) {
  }
}
