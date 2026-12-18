package com.igmun.homefinance.account.domain;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequestScope
public class AccountMap {

  private final Map<Long, Account> accountMap;

  public AccountMap(AccountRepository accountRepository) {
    this.accountMap = accountRepository.getAll().stream()
      .collect(Collectors.toMap(Account::getId, Function.identity()));
  }

  public Account get(Long id) {
    return accountMap.get(id);
  }
}
