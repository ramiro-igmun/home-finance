import {AfterViewChecked, Component, ElementRef, ViewChild} from '@angular/core';
import {PositionType} from "../../../positions/model/Position";
import {PeriodsService, TimePeriod} from "../../../shared/services/periods.service";
import {map, Observable, tap} from "rxjs";

@Component({
  selector: 'app-dashboard-page',
  templateUrl: './dashboard-page.component.html',
  styleUrls: ['./dashboard-page.component.scss']
})
export class DashboardPageComponent {

  @ViewChild('income_expense', {read: ElementRef}) incomeExpense = {} as ElementRef<HTMLDivElement>;
  @ViewChild('position_list', {read: ElementRef}) positionList = {} as ElementRef<HTMLDivElement>;
  @ViewChild('expense', {read: ElementRef}) expense = {} as ElementRef<HTMLDivElement>;
  @ViewChild('expense_summary', {read: ElementRef}) expenseSummary = {} as ElementRef<HTMLDivElement>;

  incomeExpenseRendered = false;
  expenseRendered = false;

  constructor() {
  }

  dataFilter: { type?: PositionType; date?: string } = {};

  onDataFilter($event: { type?: PositionType; date?: string }) {
    this.dataFilter = $event;
  }

  onIncomeExpenseRendered() {
    this.incomeExpenseRendered = true;
    this.positionList.nativeElement.style.maxHeight = this.incomeExpense.nativeElement.offsetHeight + 'px';
  }

  onExpenseRendered() {
    this.expenseRendered = true;
    this.expenseSummary.nativeElement.style.maxHeight = this.expense.nativeElement.offsetHeight + 'px';
  }
}
