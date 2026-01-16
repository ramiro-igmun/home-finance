package com.igmun.homefinance;

import com.igmun.homefinance.position.application.ImportService;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionCsvDto;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionCsvRepository;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@SpringBootApplication @EnableJdbcRepositories @RequiredArgsConstructor public class HomeFinanceApplication implements CommandLineRunner {

  private final RawPositionCsvRepository rawPositionCsvRepository;
  private final ImportService importService;

  public static void main(String[] args) {
    SpringApplication.run(HomeFinanceApplication.class, args);
  }

  @Override
  public void run(String... args) throws IOException {
    List<RawPositionCsvDto> rawPositions = rawPositionCsvRepository.getList();
    Map<String, List<RawPositionCsvDto>> positionsByAccount = rawPositions.stream()
      .collect(Collectors.groupingBy(RawPositionCsvDto::getAccount));

    positionsByAccount.forEach((account, positions) -> {
      importService.importCsvPositions(positions, account);
    });
  }
}
