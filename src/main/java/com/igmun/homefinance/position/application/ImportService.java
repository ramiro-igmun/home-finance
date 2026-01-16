package com.igmun.homefinance.position.application;

import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountRepository;
import com.igmun.homefinance.account.domain.AccountType;
import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.categoryindex.domain.CategoryIndex;
import com.igmun.homefinance.categoryindex.domain.CategoryIndexRepository;
import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.position.domain.PositionRepository;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionCsvDto;
import com.igmun.homefinance.position.infrastructure.dto.RawPosition;
import com.igmun.homefinance.position.infrastructure.excel.ExcelPositionRepository;
import com.igmun.homefinance.position.infrastructure.excel.ExcelPositionRepository.ImportType;
import com.igmun.homefinance.position.infrastructure.csv.RawPositionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ImportService {
  private final ExcelPositionRepository excelRepository;
  private final RawPositionMapper rawPositionMapper;
  private final PositionRepository positionRepository;
  private final CategoryIndexRepository categoryIndexRepository;
  private final CategoryRepository categoryRepository;
  private final AccountRepository accountRepository;

  public ImportResult importMovements(InputStream excelFile, String account, ImportType type)
      throws IOException {
    List<RawPosition> rawPositions = excelRepository.readFromExcel(excelFile, account, type);

    return importRawPositions(rawPositions, account, type == ImportType.CARD);
  }

  public ImportResult importCsvPositions(List<RawPositionCsvDto> rawPositions, String account) {
    return importRawPositions(rawPositions, account, false);
  }

  private ImportResult importRawPositions(List<? extends RawPosition> rawPositions, String account,
                                          boolean isCardType) {
    String effectiveAccountName = isCardType ? account + " (Card)" : account;
    Long accountId = getOrCreateAccount(effectiveAccountName, isCardType);

    List<Position> newPositions = rawPositions.stream()
      .map(rawPositionMapper::fromRawPosition)
      .collect(Collectors.toList());

    List<Position> filteredPositions = newPositions.stream()
      .filter(position -> !position.getDescription().contains("TARJ.CRDTO"))
      .map(this::setCategory)
      .peek(position -> position.setAccountId(accountId))
      .toList();

    Map<Long, List<Position>> persistedPositions = positionRepository.getAll().stream()
      .filter(p -> p.getAccountId() != null)
      .collect(Collectors.groupingBy(Position::getAccountId));

    List<Position> persisted = persistedPositions.get(accountId);
    int skipped = 0;
    LocalDate newestDate = null;

    if (persisted == null || persisted.isEmpty()) {
      positionRepository.saveAll(filteredPositions);
      newestDate = filteredPositions.stream()
        .map(Position::getDate)
        .max(LocalDate::compareTo)
        .orElse(null);
    } else {
      Position newestPosition = positionRepository.getNewestPosition(accountId);
      List<Position> afterNewestPosition = filteredPositions.stream()
        .filter(position -> position.getDate().isAfter(newestPosition.getDate()))
        .toList();
      skipped = filteredPositions.size() - afterNewestPosition.size();
      positionRepository.saveAll(afterNewestPosition);
      newestDate = afterNewestPosition.stream()
        .map(Position::getDate)
        .max(LocalDate::compareTo)
        .orElse(null);
    }

    return new ImportResult(effectiveAccountName, filteredPositions.size() - skipped, skipped, newestDate);
  }

  private Long getOrCreateAccount(String accountName, boolean isCardType) {
    return accountRepository.findByName(accountName)
      .map(Account::getId)
      .orElseGet(() -> {
        AccountType type = isCardType ? AccountType.CREDIT_CARD : AccountType.CHECKING;
        Account newAccount = new Account(accountName, type, "#808080");
        return accountRepository.save(newAccount).getId();
      });
  }

  private Position setCategory(Position position) {
    return categoryIndexRepository.findByDescription(position.getDescription())
      .map(CategoryIndex::categoryId)
      .map(categoryRepository::findById)
      .map(category -> {
        position.setCategory(category.orElse(null));
        return position;
      }).orElseGet(() -> {
        position.setCategory(categoryRepository.findById(1L).orElse(null));
        return position;
      });
  }

  public record ImportResult(String account, int imported, int skipped, LocalDate newestDate) {
  }
}
