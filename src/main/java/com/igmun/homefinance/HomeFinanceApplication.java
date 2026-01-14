package com.igmun.homefinance;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.categoryindex.domain.CategoryIndex;
import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionCsvDto;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionCsvRepository;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionMapper;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication @RequiredArgsConstructor public class HomeFinanceApplication {

  private final RawPositionCsvRepository rawPositionCsvRepository;
  private final RawPositionMapper rawPositionMapper;
  private final PositionRepository positionRepository;
  private final CategoryIndexRepository categoryIndexRepository;
  private final JdbcTemplate jdbcTemplate;
  private final CategoryRepository categoryRepository;

  public static void main(String[] args) {
    SpringApplication.run(HomeFinanceApplication.class, args);
  }

  @Bean
  public void setupData() throws IOException {
    List<RawPositionCsvDto> rawPositions = rawPositionCsvRepository.getList();
    Map<String, List<Position>> newPositions =
      rawPositions.stream().map(rawPositionMapper::fromRawPosition)
        .collect(Collectors.groupingBy(Position::getAccount));
    Map<String, List<Position>> persistedPositions =
      positionRepository.getAll().stream().collect(Collectors.groupingBy(Position::getAccount));

    newPositions.keySet().forEach(account -> {
      List<Position> positions = newPositions.get(account).stream()
        .filter(position -> !position.getDescription().contains("TARJ.CRDTO"))
        .map(this::setCategory)
        .toList();
      List<Position> persisted = persistedPositions.get(account);
      if (persisted == null || persisted.isEmpty()) {
        positionRepository.saveAll(positions);
      } else {
        Position newestPosition = positionRepository.getNewestPosition(account);
        List<Position> afterNewestPosition = positions.stream()
          .filter(position -> position.getDate().isAfter(newestPosition.getDate()))
          .toList();
        positionRepository.saveAll(
          Stream.concat(persisted.stream(), afterNewestPosition.stream()).toList());
      }
    });
  }

  private Position setCategory(Position position) {
    return categoryIndexRepository.findByDescription(position.getDescription())
      .map(CategoryIndex::categoryId)
      .map(categoryRepository::findById)
      .map(category -> {
        position.setCategory(category.orElse(null));
        return position;
      }).orElseGet(() -> {
        position.setCategory(categoryRepository.findById(1L).orElse(null));
        return position;
      });
  }

  public void deleteAllPositions() {
    jdbcTemplate.execute("DELETE FROM POSITION WHERE DESCRIPTION = 'PAGO RECIBO 4921074093651209'");
    jdbcTemplate.execute("DELETE FROM POSITION WHERE DESCRIPTION = 'PAGO RECIBO 4921074083071202'");
    jdbcTemplate.execute("DELETE FROM POSITION WHERE DESCRIPTION = 'TARJ.CRDTO 4921074083071202'");
    jdbcTemplate.execute("DELETE FROM POSITION WHERE DESCRIPTION = 'TARJ.CRDTO 4921074093651209'");
  }
  //
  //  public void createCategoryIndex() {
  //    List<Position> positions = positionRepository.getAll();
  //    positions.forEach(position -> {
  //      if (position.getCategory() != null) {
  //        CategoryIndex categoryIndex =
  //          categoryIndexRepository.findByDescription(position.getDescription()).map(index -> {
  //            new CategoryIndex(index.id(), position.getDescription(),
  //              position.getCategory().getId());
  //            return index;
  //          }).orElse(new CategoryIndex(position.getDescription(), position.getCategory().getId()));
  //        categoryIndexRepository.save(categoryIndex);
  //      }
  //    });
  //  }
}
