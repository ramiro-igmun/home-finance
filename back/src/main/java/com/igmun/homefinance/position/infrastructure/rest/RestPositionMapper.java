package com.igmun.homefinance.position.infrastructure.rest;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountMap;
import com.igmun.homefinance.position.domain.Position;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class RestPositionMapper {

  private final AccountMap accountMap;

  public RestPositionDto fromPosition(Position position) {
    String accountName = null;
    if (position.getAccountId() != null) {
      Account account = accountMap.get(position.getAccountId());
      if (account != null) {
        accountName = account.getName();
      }
    }
    return new RestPositionDto(position.getId(),
      position.getDate(),
      position.getAmount().setScale(2, RoundingMode.DOWN).toPlainString(),
      position.getParentCategory().getTag(),
      position.getCategory().getTag(),
      position.getType().toString(),
      position.getDescription(),
      position.getAccountId(),
      accountName);
  }
}
