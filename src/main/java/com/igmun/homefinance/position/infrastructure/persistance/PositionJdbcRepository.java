package com.igmun.homefinance.position.infrastructure.persistance;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PositionJdbcRepository extends CrudRepository<PositionJdbc, Long> {
  List<PositionJdbc> findByDescription(String description);
  List<PositionJdbc> findByDescriptionContaining(String description);
  List<PositionJdbc> findByCategoryId(Long categoryId);
  @Query("select * from POSITION p where p.DATE <= :endDate and p.DATE >= :beginDate order by DATE")
  List<PositionJdbc> findByDateBetween(@Param("beginDate") LocalDate beginDate, @Param("endDate") LocalDate endDate);
  @Query("select p.* from POSITION p join CATEGORY c on p.CATEGORY_ID = c.ID where p.DATE <= :endDate and p.DATE >= :beginDate and (c.TAG is null or c.TAG not in (:exclusions)) order by DATE")
  List<PositionJdbc> findByDateBetweenExcluding(@Param("beginDate") LocalDate beginDate,
    @Param("endDate") LocalDate endDate,
    @Param("exclusions") List<String> exclusions);
  @Query("select top 1 * from POSITION order by DATE")
  PositionJdbc getOldestPosition();
  @Query("select top 1 * from POSITION where ACCOUNT_ID = :accountId order by DATE")
  PositionJdbc getOldestPositionByAccountId(@Param("accountId") Long accountId);
  @Query("select top 1 * from POSITION order by DATE desc")
  PositionJdbc getNewestPosition();
  @Query("select top 1 * from POSITION where ACCOUNT_ID = :accountId order by DATE desc")
  PositionJdbc getNewestPositionByAccountId(@Param("accountId") Long accountId);
}
