package com.igmun.homefinance.account.infraestructure.persistance;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountType;
import org.springframework.stereotype.Component;

@Component
public class AccountJdbcMapper {

  public AccountJdbc fromAccount(Account account) {
    return new AccountJdbc(
      account.getId(),
      account.getName(),
      account.getType() != null ? account.getType().name() : null,
      account.getColor()
    );
  }

  public Account toAccount(AccountJdbc accountJdbc) {
    return new Account(
      accountJdbc.getId(),
      accountJdbc.getName(),
      accountJdbc.getType() != null ? AccountType.valueOf(accountJdbc.getType()) : null,
      accountJdbc.getColor()
    );
  }
}
