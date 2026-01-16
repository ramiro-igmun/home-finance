package com.igmun.homefinance.account.application;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class DeleteAccountService {

  private final AccountRepository accountRepository;

  public void deleteAccount(Long id) {
    Account account = accountRepository.findById(id)
      .orElseThrow(() -> new NoSuchElementException("Account not found with id: " + id));
    accountRepository.delete(account);
  }
}
