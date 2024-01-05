package com.igmun.homefinance.graph.domain.extractor;

import com.igmun.homefinance.graph.domain.RawData;
import com.igmun.homefinance.position.domain.Position;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Component;

@Component
public class AccumulatedBalanceDataExtractor implements RawDataExtractor {
  @Override
  public RawData extractData(List<Position> positions) {
    Map<String, Double> monthlySum = new TreeMap<>();
    Map<String, Double> accumulatedBalance = new LinkedHashMap<>();
    double accumulated = 0;

    for (Position position : positions) {
        String dateKey = YearMonth.from(position.getDate()).atDay(1).toString();
        double amount = position.getAmount().doubleValue();
        monthlySum.put(dateKey, monthlySum.getOrDefault(dateKey, 0.0) + amount);
    }

    for (Map.Entry<String, Double> entry : monthlySum.entrySet()) {
        accumulated += entry.getValue();
        accumulatedBalance.put(entry.getKey(), accumulated);
    }

    return new RawData(Map.of(new RawData.Series("Balance"), accumulatedBalance));
  }
}
