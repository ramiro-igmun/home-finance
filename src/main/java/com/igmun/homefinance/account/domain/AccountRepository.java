package com.igmun.homefinance.account.domain;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
  Optional<Account> findById(Long id);
  Optional<Account> findByName(String name);
  List<Account> getAll();
  Account save(Account account);
  void delete(Account account);
}
