package com.igmun.homefinance.position.infrastructure.persistance;

import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PositionJdbcRepositoryTest {
  @Autowired
  private PositionJdbcRepository positionJdbcRepository;
  @Autowired
  private CategoryIndexRepository categoryIndexRepository;

  @Test
  void testGetOldest() {
    PositionJdbc oldestPosition = positionJdbcRepository.getOldestPosition();
    assertThat(oldestPosition).isNotNull();
  }

  @Test
  void testExclusions() {
    List<PositionJdbc> sinComida =
      positionJdbcRepository.findByDateBetweenExcluding(LocalDate.of(2023, 1, 1),
        LocalDate.of(2023, 1, 31), List.of("COMIDA"));
  }

  @Test
  void delete() {
    categoryIndexRepository.deleteByCategoryId(9L);
  }
}
