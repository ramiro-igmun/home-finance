package com.igmun.homefinance.summary.infraestructure.rest;

import com.igmun.homefinance.summary.application.ExpenseSummaryService;
import com.igmun.homefinance.summary.application.MonthlySummaryService;
import com.igmun.homefinance.summary.domain.ExpensesSummary;
import com.igmun.homefinance.summary.domain.MonthlySummary;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v0/expenses-summary")
@RequiredArgsConstructor
public class ExpensesSummaryController {

    private final ExpensesSummaryMapper expensesSummaryMapper;
    private final ExpenseSummaryService expensesSummaryService;
    private final MonthlySummaryService monthlySummaryService;

    @GetMapping
    public ResponseEntity<ExpensesSummaryDto> getExpensesSummary(@RequestParam LocalDate start
      , @RequestParam LocalDate end) {
        ExpensesSummary expensesSummary = expensesSummaryService.expensesSummary(start, end); // using the service to fetch the ExpensesSummary
        ExpensesSummaryDto dto = expensesSummaryMapper.toDto(expensesSummary);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlySummary> getMonthlyExpensesSummary(@RequestParam int year, @RequestParam(required = false, defaultValue = "") List<String> exclusions) {
        MonthlySummary monthlySummary = monthlySummaryService.monthlySummary(year, exclusions); // using the service to fetch the ExpensesSummary
        return ResponseEntity.ok(monthlySummary);
    }
}
