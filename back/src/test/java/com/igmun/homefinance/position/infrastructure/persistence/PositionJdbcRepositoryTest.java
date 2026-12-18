package com.igmun.homefinance.position.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PositionJdbcRepositoryTest {
  private static final long SUPERMERCADO_ID = 12L;

  @Autowired
  private PositionJdbcRepository positionJdbcRepository;

  @Test
  void testGetOldest() {
    PositionJdbc oldestPosition = positionJdbcRepository.getOldestPosition();
    assertThat(oldestPosition).isNotNull();
    assertThat(oldestPosition.getDate()).isBefore(LocalDate.now().minusMonths(6));
  }

  @Test
  void testExclusions() {
    LocalDate end = LocalDate.now();
    LocalDate begin = end.minusMonths(3);

    List<PositionJdbc> all =
      positionJdbcRepository.findByDateBetweenExcluding(begin, end, List.of("NONE"));
    List<PositionJdbc> withoutSupermarket =
      positionJdbcRepository.findByDateBetweenExcluding(begin, end, List.of("SUPERMERCADO"));

    assertThat(all).anyMatch(p -> p.getCategoryId() == SUPERMERCADO_ID);
    assertThat(withoutSupermarket)
      .isNotEmpty()
      .noneMatch(p -> p.getCategoryId() == SUPERMERCADO_ID);
  }
}
