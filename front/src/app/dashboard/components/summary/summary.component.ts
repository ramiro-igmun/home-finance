import {Component, Input} from '@angular/core';
import {Observable, of, switchMap} from "rxjs";
import {FilterService} from "../../../shared/services/filter.service";
import {ExpensesSummaryHttpService} from "../../services/expenses-summary-http.service";
import {map} from "rxjs/operators";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {MonthlySummary, CategorySummary} from "../../model/ExpenseSummary";

@Component({
  selector: 'app-summary',
  templateUrl: './summary.component.html',
  styleUrls: ['./summary.component.scss']
})
export class SummaryComponent {

  @Input() summary: CategorySummary[] = [];
  columnsToDisplay = ['category', 'january', 'february', 'march', 'april', 'may', 'june',
    'july', 'august', 'september', 'october', 'november', 'december', 'monthlyAverage', 'total'];
}
