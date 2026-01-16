package com.igmun.homefinance.account.infraestructure.persistance;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Table("ACCOUNT")
@RequiredArgsConstructor
public class AccountJdbc {
  @Id
  private final Long id;
  private final String name;
  private final String type;
  private final String color;
}
