package com.igmun.homefinance.position.infrastructure.persistance;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PositionJdbcRepositoryTest {
  @Autowired
  private PositionJdbcRepository positionJdbcRepository;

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
}
