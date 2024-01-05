package com.igmun.homefinance.graph.domain.converter;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.category.domain.CategoryRepository;
import com.igmun.homefinance.graph.domain.ObjectData;
import com.igmun.homefinance.graph.domain.extractor.CategoryExpenseDataExtractor;
import com.igmun.homefinance.position.domain.Position;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CategoryExpenseDataConverter extends DataConverter<CategoryExpenseDataExtractor> {

  public CategoryExpenseDataConverter(CategoryExpenseDataExtractor rawDataExtractor, CategoryRepository categoryRepository) {
    super(rawDataExtractor);
  }

  @Override
  public ObjectData getData(List<Position> positions) {
    return super.getData(positions);
  }
}
