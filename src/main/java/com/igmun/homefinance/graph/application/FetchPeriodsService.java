package com.igmun.homefinance.graph.application;

import com.igmun.homefinance.graph.domain.TimePeriod;
import com.igmun.homefinance.position.domain.PositionRepository;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FetchPeriodsService {
  private final PositionRepository positionRepository;

  public List<TimePeriod> fetchPeriods() {
    LocalDate beginDate = positionRepository.getOldestPosition().getDate();
    LocalDate endDate = positionRepository.getNewestPosition().getDate();
    return getTimePeriods(beginDate, endDate);
  }

  private List<TimePeriod> getTimePeriods(LocalDate beginDate, LocalDate endDate) {
    List<TimePeriod> timePeriods = new ArrayList<>();
    Set<Integer> addedYears = new HashSet<>();
    int totalMonths = (int) beginDate.until(endDate).toTotalMonths() + 1;
    IntStream.range(0, totalMonths).forEach(i -> {
      LocalDate date = beginDate.plusMonths(i);
      YearMonth yearMonth = YearMonth.from(date);
      timePeriods.add(new TimePeriod(
        yearMonth.getYear() + " " + yearMonth.getMonth().toString(),
        yearMonth.atDay(1).toString(),
        yearMonth.atEndOfMonth().toString()));
      if (addedYears.add(yearMonth.getYear())) {
        timePeriods.add(getYearPeriod(yearMonth.getYear()));
      }
    });
    return timePeriods;

  }

  private static TimePeriod getYearPeriod(int year) {
    LocalDate startOfYear = Year.of(year).atMonthDay(MonthDay.of(1, 1));
    LocalDate endOfYear = Year.of(year).atMonthDay(MonthDay.of(12, 31));
    return new TimePeriod(String.valueOf(year), startOfYear.toString(), endOfYear.toString());
  }
}
