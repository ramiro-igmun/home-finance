package com.igmun.homefinance.position.infrastructure.rest;

import java.time.LocalDate;

public record RestPositionDto(
  Long id,
  LocalDate date,
  String amount,
  String categoryGroup,
  String category,
  String type,
  String description,
  Long accountId,
  String accountName
) {
}
