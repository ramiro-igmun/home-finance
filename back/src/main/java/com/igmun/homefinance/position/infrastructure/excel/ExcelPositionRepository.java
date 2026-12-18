package com.igmun.homefinance.position.infrastructure.excel;

import com.igmun.homefinance.position.infrastructure.dto.RawPosition;
import lombok.Getter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelPositionRepository {

  public List<RawPosition> readFromExcel(InputStream inputStream, String account, ImportType type)
      throws IOException {
    List<RawPosition> positions = new ArrayList<>();

    try (Workbook workbook = WorkbookFactory.create(inputStream)) {
      Sheet sheet = workbook.getSheetAt(0);

      int headerRowIndex = 6;
      int dataStartRowIndex = 8;

      Row headerRow = sheet.getRow(headerRowIndex);
      if (headerRow == null) {
        throw new IOException("Invalid Excel format: header row not found at row 7");
      }

      int[] columnIndices = findColumnIndices(headerRow, type);

      for (int i = dataStartRowIndex; i <= sheet.getLastRowNum(); i++) {
        Row row = sheet.getRow(i);
        if (row == null || isEmptyRow(row)) {
          continue;
        }

        RawPositionExcelDto dto = parseRow(row, columnIndices, account, type);
        if (dto != null) {
          positions.add(dto);
        }
      }
    }

    return positions;
  }

  private int[] findColumnIndices(Row headerRow, ImportType type) {
    int dateIdx = -1;
    int descriptionIdx = -1;
    int valueDateIdx = -1;
    int amountIdx = -1;
    int balanceIdx = -1;

    for (int i = 0; i < headerRow.getLastCellNum(); i++) {
      Cell cell = headerRow.getCell(i);
      if (cell == null || cell.getCellType() != CellType.STRING) {
        continue;
      }
      String header = cell.getStringCellValue().toLowerCase().trim();

      if (header.equals("fecha")) {
        dateIdx = i;
      } else if (header.equals("concepto")) {
        descriptionIdx = i;
      } else if (header.equals("fecha valor") || header.equals("fecha de operación")) {
        valueDateIdx = i;
      } else if (header.equals("importe") || header.equals("importe de la operación")) {
        amountIdx = i;
      } else if (header.equals("saldo")) {
        balanceIdx = i;
      }
    }

    return new int[]{dateIdx, descriptionIdx, valueDateIdx, amountIdx, balanceIdx};
  }

  private RawPositionExcelDto parseRow(Row row, int[] columnIndices, String account, ImportType type) {
    int dateIdx = columnIndices[0];
    int descriptionIdx = columnIndices[1];
    int valueDateIdx = columnIndices[2];
    int amountIdx = columnIndices[3];
    int balanceIdx = columnIndices[4];

    LocalDate date = parseDate(row, dateIdx);
    String description = parseString(row, descriptionIdx);
    LocalDate valueDate = parseDate(row, valueDateIdx);
    BigDecimal amount = parseAmount(row, amountIdx);
    BigDecimal balance = type == ImportType.ACCOUNT ? parseAmount(row, balanceIdx) : null;

    if (date == null || amount == null) {
      return null;
    }

    RawPositionExcelDto dto = new RawPositionExcelDto(date, description, valueDate, amount, balance);
    dto.setAccount(account);
    return dto;
  }

  private LocalDate parseDate(Row row, int cellIndex) {
    if (cellIndex < 0) {
      return null;
    }
    Cell cell = row.getCell(cellIndex);
    if (cell == null) {
      return null;
    }

    if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
      return cell.getLocalDateTimeCellValue().toLocalDate();
    } else if (cell.getCellType() == CellType.STRING) {
      String dateStr = cell.getStringCellValue();
      return parseDateString(dateStr);
    }
    return null;
  }

  private LocalDate parseDateString(String dateStr) {
    try {
      String[] parts = dateStr.split("/");
      if (parts.length == 3) {
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        return LocalDate.of(year, month, day);
      }
    } catch (NumberFormatException e) {
      return null;
    }
    return null;
  }

  private BigDecimal parseAmount(Row row, int cellIndex) {
    if (cellIndex < 0) {
      return null;
    }
    Cell cell = row.getCell(cellIndex);
    if (cell == null) {
      return null;
    }

    if (cell.getCellType() == CellType.NUMERIC) {
      return BigDecimal.valueOf(cell.getNumericCellValue());
    } else if (cell.getCellType() == CellType.STRING) {
      String amountStr = cell.getStringCellValue()
        .replace("\"", "")
        .replace(",", "")
        .trim();
      if (amountStr.isEmpty()) {
        return BigDecimal.ZERO;
      }
      try {
        return new BigDecimal(amountStr);
      } catch (NumberFormatException e) {
        return null;
      }
    }
    return null;
  }

  private String parseString(Row row, int cellIndex) {
    if (cellIndex < 0) {
      return "";
    }
    Cell cell = row.getCell(cellIndex);
    if (cell == null) {
      return "";
    }
    return cell.getStringCellValue();
  }

  private boolean isEmptyRow(Row row) {
    for (int i = 0; i < 5; i++) {
      Cell cell = row.getCell(i);
      if (cell != null && cell.getCellType() != CellType.BLANK) {
        if (cell.getCellType() == CellType.STRING && !cell.getStringCellValue().isEmpty()) {
          return false;
        }
        if (cell.getCellType() != CellType.STRING) {
          return false;
        }
      }
    }
    return true;
  }

  @Getter
  public enum ImportType {
    ACCOUNT,
    CARD
  }
}
