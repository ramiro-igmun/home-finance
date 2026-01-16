package com.igmun.homefinance.position.infrastructure.excel;

import com.igmun.homefinance.position.infrastructure.dto.RawPosition;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class RawPositionExcelDto implements RawPosition {
  private LocalDate date;
  private String description;
  private LocalDate valueDate;
  private BigDecimal amount;
  private BigDecimal balance;
  private String account;

  public RawPositionExcelDto(LocalDate date, String description, LocalDate valueDate,
                              BigDecimal amount, BigDecimal balance) {
    this.date = date;
    this.description = description;
    this.valueDate = valueDate;
    this.amount = amount;
    this.balance = balance;
  }
}
