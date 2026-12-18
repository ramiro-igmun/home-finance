import {Component} from '@angular/core';
import {FilterService} from "../../../shared/services/filter.service";
import {ExpensesSummaryHttpService} from "../../services/expenses-summary-http.service";
import {Observable, of, switchMap} from "rxjs";
import {map} from "rxjs/operators";
import {CategorySummary, MonthlySummary} from "../../model/ExpenseSummary";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-expenses-summary',
  templateUrl: './expenses-summary.component.html',
  styleUrls: ['./expenses-summary.component.scss']
})
export class ExpensesSummaryComponent {
  expensesSummary$: Observable<CategorySummary[]> = of([]);

  constructor(filterService: FilterService,
              summaryService: ExpensesSummaryHttpService) {
    this.expensesSummary$ = filterService.filter.pipe(
      switchMap(({timePeriod: {name}, exclusions}) => summaryService.getExpenseSummary(name, exclusions)),
      map((response: MonthlySummary) => response?.summary || []),
      takeUntilDestroyed()
    );
  }
}
