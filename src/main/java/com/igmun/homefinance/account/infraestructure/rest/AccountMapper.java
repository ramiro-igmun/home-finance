package com.igmun.homefinance.account.infraestructure.rest;

import com.igmun.homefinance.account.domain.Account;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class AccountMapper {

  public AccountDto fromAccount(Account account) {
    return new AccountDto(
      account.getId(),
      account.getName(),
      account.getType() != null ? account.getType().name() : null,
      account.getColor()
    );
  }

  public List<AccountDto> fromAccountList(Collection<Account> accounts) {
    return accounts.stream()
      .map(this::fromAccount)
      .toList();
  }
}
