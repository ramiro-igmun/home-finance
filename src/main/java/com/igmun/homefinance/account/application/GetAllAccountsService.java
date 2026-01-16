package com.igmun.homefinance.account.application;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetAllAccountsService {

  private final AccountRepository accountRepository;

  public List<Account> getAllAccounts() {
    return accountRepository.getAll();
  }

  public Optional<Account> getAccountById(Long id) {
    return accountRepository.findById(id);
  }

  public Optional<Account> getAccountByName(String name) {
    return accountRepository.findByName(name);
  }
}
