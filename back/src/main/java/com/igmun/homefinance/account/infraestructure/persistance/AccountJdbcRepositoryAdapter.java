package com.igmun.homefinance.account.infraestructure.persistance;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
@RequiredArgsConstructor
public class AccountJdbcRepositoryAdapter implements AccountRepository {

  private final AccountJdbcRepository accountJdbcRepository;
  private final AccountJdbcMapper mapper;

  @Override
  public Optional<Account> findById(Long id) {
    return accountJdbcRepository.findById(id).map(mapper::toAccount);
  }

  @Override
  public Optional<Account> findByName(String name) {
    return accountJdbcRepository.findByName(name).map(mapper::toAccount);
  }

  @Override
  public List<Account> getAll() {
    return StreamSupport.stream(accountJdbcRepository.findAll().spliterator(), false)
      .map(mapper::toAccount)
      .toList();
  }

  @Override
  public Account save(Account account) {
    AccountJdbc saved = accountJdbcRepository.save(mapper.fromAccount(account));
    return mapper.toAccount(saved);
  }

  @Override
  public void delete(Account account) {
    accountJdbcRepository.findByName(account.getName())
      .ifPresent(accountJdbcRepository::delete);
  }
}
