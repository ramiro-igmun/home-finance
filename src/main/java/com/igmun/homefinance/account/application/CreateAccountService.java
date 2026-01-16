package com.igmun.homefinance.account.application;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import com.igmun.homefinance.account.domain.AccountType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateAccountService {

  private final AccountRepository accountRepository;

  public Account createAccount(String name, AccountType type, String color) {
    if (accountRepository.findByName(name).isPresent()) {
      throw new IllegalArgumentException("Account with name '" + name + "' already exists");
    }
    Account account = new Account(name, type, color);
    return accountRepository.save(account);
  }
}
