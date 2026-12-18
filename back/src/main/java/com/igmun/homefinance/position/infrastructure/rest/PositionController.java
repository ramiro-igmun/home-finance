package com.igmun.homefinance.position.infrastructure.rest;

import com.igmun.homefinance.position.application.AssignCategoryService;
import com.igmun.homefinance.position.application.BalanceService;
import com.igmun.homefinance.position.application.FetchPositionsService;
import com.igmun.homefinance.position.application.ImportService;
import com.igmun.homefinance.position.application.UpdateDescriptionService;
import com.igmun.homefinance.position.domain.Balance;
import com.igmun.homefinance.position.infrastructure.excel.ExcelPositionRepository.ImportType;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@CrossOrigin("*") @RestController @RequestMapping("/api/v0/positions") @RequiredArgsConstructor public class PositionController {

  private final RestPositionMapper restPositionMapper;
  private final FetchPositionsService retrievePositionsService;
  private final AssignCategoryService assignCategoryService;
  private final BalanceService balanceService;
  private final ImportService importService;
  private final UpdateDescriptionService updateDescriptionService;

  @GetMapping
  public ListPositionsResponse retrievePositions(
    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate beginDate,
    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
    List<RestPositionDto> positions =
      retrievePositionsService.retrievePositions(beginDate, endDate).stream()
        .map(restPositionMapper::fromPosition).toList();
    return new ListPositionsResponse(positions);
  }

  @GetMapping("/balance")
  public Balance balance(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate beginDate,
    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
    @RequestParam(required = false, defaultValue = "") List<String> exclusions) {
    return balanceService.getBalance(beginDate, endDate, exclusions);
  }

  @PutMapping("category")
  @ResponseStatus(HttpStatus.CREATED)
  public void assignCategory(
    @RequestBody AssignCategoryRequest assignCategoryRequest) {
    assignCategoryService.assignCategory(assignCategoryRequest.description(),
      assignCategoryRequest.tag());
  }

  @PutMapping("description")
  @ResponseStatus(HttpStatus.CREATED)
  public void updateDescription(
    @RequestBody UpdateDescriptionRequest updateDescriptionRequest) {
    updateDescriptionService.updateDescription(updateDescriptionRequest.id(),
      updateDescriptionRequest.newDescription());
  }

  public record UpdateDescriptionRequest(Long id, String newDescription) {}

  private static final Set<String> ALLOWED_EXTENSIONS = Set.of("xls", "xlsx");

  @PostMapping(value = "/import/account", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImportResponse> importAccountMovements(
      @RequestParam String account,
      @RequestParam MultipartFile file) {
    return importMovements(account, file, ImportType.ACCOUNT);
  }

  @PostMapping(value = "/import/card", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImportResponse> importCardMovements(
      @RequestParam String account,
      @RequestParam MultipartFile file) {
    return importMovements(account, file, ImportType.CARD);
  }

  private ResponseEntity<ImportResponse> importMovements(String account, MultipartFile file, ImportType type) {
    if (file.isEmpty()) {
      return ResponseEntity.badRequest()
          .body(new ImportResponse(account, 0, 0, "File is empty"));
    }

    String filename = file.getOriginalFilename();
    if (filename == null || !hasValidExtension(filename)) {
      return ResponseEntity.badRequest()
          .body(new ImportResponse(account, 0, 0, "Invalid file format. Allowed: .xls, .xlsx"));
    }

    try {
      ImportService.ImportResult result = importService.importMovements(
          file.getInputStream(), account, type);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ImportResponse(account, result.imported(), result.skipped(), "Success"));
    } catch (IOException e) {
      return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
          .body(new ImportResponse(account, 0, 0, "Failed to process file: " + e.getMessage()));
    }
  }

  private boolean hasValidExtension(String filename) {
    int dotIndex = filename.lastIndexOf('.');
    if (dotIndex == -1) {
      return false;
    }
    String extension = filename.substring(dotIndex + 1).toLowerCase();
    return ALLOWED_EXTENSIONS.contains(extension);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deletePosition(@PathVariable Long id) {
    retrievePositionsService.deletePosition(id);
  }

}
