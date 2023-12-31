package com.igmun.homefinance.graph.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PrimitiveData(List<Dataset> datasets, List<String> labels) {
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Dataset(List<BigDecimal> data, String label, String type, List<String> backgroundColor){
    public Dataset(List<BigDecimal> data, String label) {
      this(data, label, null, null);
    }

    public Dataset withColors(List<String> colors) {
      return new Dataset(data, label, type, colors);
    }
  }

  public static PrimitiveData empty() {
    return new PrimitiveData(Collections.emptyList(), new ArrayList<>());
  }

  public PrimitiveData addDataSet(Dataset dataset) {
    List<Dataset> newDatasets = Stream.concat(datasets.stream(), Stream.of(dataset)).toList();
    return new PrimitiveData(newDatasets, labels);
  }
}
