package com.igmun.homefinance.position.infrastructure.csv;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.deser.std.NumberDeserializers;
import com.igmun.homefinance.position.infrastructure.dto.RawPosition;
import lombok.Data;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RawPositionCsvDto implements RawPosition {
  @JsonAlias({"fecha"})
  @JsonFormat(pattern = "dd/MM/yyyy")
  private LocalDate date;
  @JsonProperty("concepto")
  private String description;
  @JsonAlias({"fecha valor", "fecha de operación"})
  @JsonFormat(pattern = "dd/MM/yyyy")
  private LocalDate valueDate;
  @JsonProperty("importe")
  @JsonAlias({"importe", "importe de la operación"})
  @JsonDeserialize(using = CustomBigDecimalDeserializer.class)
  private BigDecimal amount;
  @JsonProperty("saldo")
  @JsonDeserialize(using = CustomBigDecimalDeserializer.class)
  private BigDecimal balance;
  private String account;

  public static class CustomBigDecimalDeserializer extends NumberDeserializers.BigDecimalDeserializer {

    @Override
    public BigDecimal deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      String value = p.getValueAsString()
        .replace("\"", "")
        .replace(",", "");
      if (value.isBlank()) {
        return BigDecimal.ZERO;
      }
      return new BigDecimal(value);
    }
  }
}
