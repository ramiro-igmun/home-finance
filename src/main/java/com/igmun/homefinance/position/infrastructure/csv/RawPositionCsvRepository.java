package com.igmun.homefinance.position.infrastructure.csv;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.SneakyThrows;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class RawPositionCsvRepository {
  public static final String DIRECTORY_PATH =
    System.getProperty("user.home") + "/.home_finance/positions_csv";
  private final ObjectMapper csvMapper = new CsvMapper()
    .registerModule(new JavaTimeModule());
  private final CsvSchema schema = CsvSchema.emptySchema().withHeader();

  public List<RawPositionCsvDto> getList() throws IOException {
   createDirectoryIfNotExists(DIRECTORY_PATH);
   return getDirectoryCsvResources(DIRECTORY_PATH).entrySet().stream()
     .flatMap(entry -> entry.getValue().stream()
       .flatMap(resource -> getRawPositionCsvDtoList(resource, entry.getKey()).stream()))
     .toList();
  }

  @SneakyThrows
  private List<RawPositionCsvDto> getRawPositionCsvDtoList(Resource resource, String account) {
    MappingIterator<RawPositionCsvDto> iterator = csvMapper
      .readerFor(RawPositionCsvDto.class)
      .with(schema)
      .readValues(resource.getInputStream());
    List<RawPositionCsvDto> rawPositionCsvDtos = iterator.readAll();
    rawPositionCsvDtos.forEach(rawPositionCsvDto -> rawPositionCsvDto.setAccount(account));
    return rawPositionCsvDtos;
  }
  public Map<String, List<Resource>> getDirectoryCsvResources(String directoryPath)
    throws IOException {
    Map<String, List<Resource>> directoryResources = new HashMap<>();
    PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(directoryPath))) {
      for (Path path : stream) {
        if (Files.isDirectory(path)) {
          String dirName = path.getFileName().toString();
          Resource[] resources = resolver.getResources("file:" + path.toString() + "/*.csv");
          directoryResources.put(dirName, StreamSupport.stream(Arrays.spliterator(resources), false).collect(
            Collectors.toList()));
        }
      }
    }

    return directoryResources;
  }

  public void createDirectoryIfNotExists(String directoryPath) throws IOException {
    Path path = Paths.get(directoryPath);
    if (!Files.exists(path)) {
      Files.createDirectories(path);
    }
  }
}
