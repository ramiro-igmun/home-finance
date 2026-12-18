package com.igmun.homefinance.account.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class Account {
  private final Long id;
  private final String name;
  private final AccountType type;
  private final String color;

  public Account(String name, AccountType type, String color) {
    this(null, name, type, color);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Account account = (Account) o;
    return name.equals(account.name);
  }

  @Override
  public int hashCode() {
    return name.hashCode();
  }
}
