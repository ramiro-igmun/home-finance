package com.igmun.homefinance.summary.infraestructure.rest;

import com.igmun.homefinance.category.domain.Category;
import com.igmun.homefinance.summary.domain.CategorySummary;
import com.igmun.homefinance.summary.domain.ExpensesSummary;
import com.igmun.homefinance.summary.domain.GroupSummary;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ExpensesSummaryMapper {

    public ExpensesSummaryDto toDto(ExpensesSummary expensesSummary) {
        ExpensesSummaryDto dto = new ExpensesSummaryDto();
        dto.setStart(expensesSummary.getStart());
        dto.setEnd(expensesSummary.getEnd());
        dto.setTotal(expensesSummary.getTotal());
        dto.setMonthlyAverage(expensesSummary.getMonthlyAverage());

      List<ExpensesSummaryDto.GroupSummaryDto> groupSummaryDtos =
        expensesSummary.getGroups().stream().map(this::toGroupSummaryDto)
          .collect(Collectors.toList());
        dto.setGroups(groupSummaryDtos);

        return dto;
    }

    private ExpensesSummaryDto.GroupSummaryDto toGroupSummaryDto(GroupSummary groupSummary) {
        ExpensesSummaryDto.GroupSummaryDto dto = new ExpensesSummaryDto.GroupSummaryDto();
        dto.setGroup(toCategoryDto(groupSummary.getGroup()));
        dto.setTotal(groupSummary.getTotal());
        dto.setMonthlyAverage(groupSummary.getMonthlyAverage());

      List<ExpensesSummaryDto.CategorySummaryDto> categorySummaryDtos =
        groupSummary.getCategories().stream().map(this::toCategorySummaryDto)
          .collect(Collectors.toList());
        dto.setCategories(categorySummaryDtos);

        return dto;
    }

    private ExpensesSummaryDto.CategorySummaryDto toCategorySummaryDto(CategorySummary categorySummary) {
        ExpensesSummaryDto.CategorySummaryDto dto = new ExpensesSummaryDto.CategorySummaryDto();
        dto.setCategory(toCategoryDto(categorySummary.getCategory()));
        dto.setTotal(categorySummary.getTotal());
        dto.setMonthlyAverage(categorySummary.getMonthlyAverage());

        return dto;
    }

    private ExpensesSummaryDto.CategoryDto toCategoryDto(Category category) {
        ExpensesSummaryDto.CategoryDto dto = new ExpensesSummaryDto.CategoryDto();
        dto.setTag(category.getTag());
        dto.setColor(category.getColor());

        return dto;
    }
}
