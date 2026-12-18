import { Component } from '@angular/core';
import {Observable, of, switchMap} from "rxjs";
import {CategorySummary, MonthlySummary} from "../../model/ExpenseSummary";
import {FilterService} from "../../../shared/services/filter.service";
import {ExpensesSummaryHttpService} from "../../services/expenses-summary-http.service";
import {map} from "rxjs/operators";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-income-summary',
  templateUrl: './income-summary.component.html',
  styleUrls: ['./income-summary.component.scss']
})
export class IncomeSummaryComponent {
  incomeSummary$: Observable<CategorySummary[]> = of([]);

  constructor(filterService: FilterService,
              summaryService: ExpensesSummaryHttpService) {
    this.incomeSummary$ = filterService.filter.pipe(
      switchMap(({timePeriod: {name}, exclusions}) => summaryService.getIncomeSummary(name, exclusions)),
      map((response: MonthlySummary) => response?.summary || []),
      takeUntilDestroyed()
    );
  }
}
