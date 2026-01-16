package com.igmun.homefinance.position.infrastructure.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface RawPosition {
  LocalDate getDate();

  String getDescription();

  LocalDate getValueDate();

  BigDecimal getAmount();

  String getAccount();

  void setAccount(String account);
}
