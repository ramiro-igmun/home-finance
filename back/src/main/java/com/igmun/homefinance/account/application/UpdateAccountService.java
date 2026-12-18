package com.igmun.homefinance.account.application;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import com.igmun.homefinance.account.domain.AccountType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UpdateAccountService {

  private final AccountRepository accountRepository;

  public Account updateAccount(Long id, String name, AccountType type, String color) {
    Account existing = accountRepository.findById(id)
      .orElseThrow(() -> new NoSuchElementException("Account not found with id: " + id));

    Account updated = new Account(id, name, type, color);
    return accountRepository.save(updated);
  }
}
