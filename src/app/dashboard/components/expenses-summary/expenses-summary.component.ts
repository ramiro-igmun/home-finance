import {Component} from '@angular/core';
import {PeriodsService} from "../../../shared/services/periods.service";
import {ExpensesSummaryHttpService} from "../../services/expenses-summary-http.service";
import {Observable, of, switchMap, tap} from "rxjs";
import {ExpensesSummary, GroupSummary, CategorySummary} from "../../model/ExpensesSummary";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {map} from "rxjs/operators";

interface FlattenedSummary {
  group: string;
  groupColor: string;
  category: string;
  categoryColor: string;
  monthlyAverage: number;
  total: number;
}

@Component({
  selector: 'app-expenses-summary',
  templateUrl: './expenses-summary.component.html',
  styleUrls: ['./expenses-summary.component.scss']
})
export class ExpensesSummaryComponent {

  expensesSummary$: Observable<FlattenedSummary[]> = of([]);

  constructor(private periodsService: PeriodsService,
              private summaryService: ExpensesSummaryHttpService) {
    this.expensesSummary$ = periodsService.selectedPeriod.pipe(
      switchMap(({start, end}) => this.summaryService.getExpensesSummary(start, end)),
      map((summary: ExpensesSummary) => this.flattenSummary(summary)),
      takeUntilDestroyed()
    );
  }

private flattenSummary(summary: ExpensesSummary): FlattenedSummary[] {
  let flattenedSummary: FlattenedSummary[] = [];
  summary.groups.forEach((group: GroupSummary) => {
    // Add a summary row for the group
    flattenedSummary.push({
      group: group.group.tag,
      groupColor: group.group.color,
      category: group.group.tag,
      categoryColor: group.group.color,
      monthlyAverage: group.monthlyAverage,
      total: group.total,
    });
    // Add rows for the categories of the group
    flattenedSummary.push(...group.categories.map((category: CategorySummary) => ({
      group: 'category',
      groupColor: group.group.color,
      category: category.category.tag,
      categoryColor: category.category.color,
      monthlyAverage: category.monthlyAverage,
      total: category.total,
    })));
  });
  flattenedSummary.push({
    group: 'Total',
    groupColor: '#000000',
    category: 'Total',
    categoryColor: '#000000',
    monthlyAverage: summary.monthlyAverage,
    total: summary.total,
  })
  return flattenedSummary;
}
}
