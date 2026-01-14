package com.igmun.homefinance.summary.infraestructure.rest;

import com.igmun.homefinance.position.domain.Position;
import com.igmun.homefinance.summary.application.IncomeExpenseSummaryService;
import com.igmun.homefinance.summary.application.MonthlySummaryService;
import com.igmun.homefinance.summary.domain.IncomeExpenseSummary;
import com.igmun.homefinance.summary.domain.MonthlySummary;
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
@RequestMapping("/api/v0/summary")
@RequiredArgsConstructor
public class SummaryController {

  private final MonthlySummaryService monthlySummaryService;
  private final IncomeExpenseSummaryService incomeExpenseSummaryService;

    @GetMapping("/expenses")
    public ResponseEntity<MonthlySummary> getMonthlyExpensesSummary(@RequestParam int year, @RequestParam(required = false, defaultValue = "") List<String> exclusions) {
        MonthlySummary monthlySummary = monthlySummaryService.monthlySummary(year, exclusions, Position.Type.EXPENSE);
        return ResponseEntity.ok(monthlySummary);
    }

    @GetMapping("/income")
    public ResponseEntity<MonthlySummary> getMonthlyIncomeSummary(@RequestParam int year, @RequestParam(required = false, defaultValue = "") List<String> exclusions) {
        MonthlySummary monthlySummary = monthlySummaryService.monthlySummary(year, exclusions, Position.Type.INCOME);
        return ResponseEntity.ok(monthlySummary);
    }

    @GetMapping("/income-expense")
    public ResponseEntity<IncomeExpenseSummary> getMonthlyIncomeExpenseSummary(@RequestParam int year, @RequestParam(required = false, defaultValue = "") List<String> exclusions) {
        IncomeExpenseSummary incomeExpenseSummary = incomeExpenseSummaryService.incomeExpenseSummary(year, exclusions);
        return ResponseEntity.ok(incomeExpenseSummary);
    }

}
