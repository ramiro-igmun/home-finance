package com.igmun.homefinance.graph.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record RawData(Map<Series, Map<String, Double>> data) {

  public RawData {
    data = Collections.unmodifiableMap(data);
  }

  public RawData addDataset(Series label, Map<String, Double> data) {
    HashMap<Series, Map<String, Double>> currentData = new HashMap<>(this.data);
    currentData.put(label, data);
    return new RawData(currentData);
  }

  public record Series(String label, String classifier, Map<String, String> properties) {
    public Series(String label) {
      this(label, "", Collections.emptyMap());
    }

    public Series(String label, String classifier) {
      this(label, classifier, Collections.emptyMap());
    }

    @Override public boolean equals(Object o) {
      if (this == o)
        return true;
      if (o == null || getClass() != o.getClass())
        return false;
      Series series = (Series) o;
      return Objects.equals(label, series.label);
    }

    @Override public int hashCode() {
      return Objects.hash(label);
    }
  }

}
