package com.igmun.homefinance.account.infrastructure.persistence;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AccountJdbcRepository extends CrudRepository<AccountJdbc, Long> {
  Optional<AccountJdbc> findByName(String name);
}
