package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.graph.domain.PrimitiveData;
import com.igmun.homefinance.graph.domain.extractor.GroupExpenseDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component public class GroupExpenseDataConverter
  extends PrimitiveDataConverter<GroupExpenseDataExtractor> {

  private final CategoryRepository categoryRepository;

  public GroupExpenseDataConverter(GroupExpenseDataExtractor rawDataExtractor,
    CategoryRepository categoryRepository) {
    super(rawDataExtractor);
    this.categoryRepository = categoryRepository;
  }

  @Override public PrimitiveData getData(List<Position> positions) {
    Map<String, String> categoryColorMap = categoryRepository.getAll().stream()
      .collect(Collectors.toMap(Category::getTag, Category::getColor));

    PrimitiveData data = super.getData(positions);

    List<PrimitiveData.Dataset> datasets = data.datasets().stream()
      .map(dataset -> dataset.withColors(
        data.labels().stream()
          .map(label -> categoryColorMap.getOrDefault(label, "grey"))
          .collect(Collectors.toList()))).toList();

    return new PrimitiveData(datasets, data.labels());
  }
}
