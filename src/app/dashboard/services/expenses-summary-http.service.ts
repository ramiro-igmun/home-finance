import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {ExpensesSummary} from "../model/ExpensesSummary";

@Injectable({
  providedIn: 'root'
})
export class ExpensesSummaryHttpService {
  private readonly url = 'http://localhost:8080/api/v0/expenses-summary'

  constructor(private httpClient: HttpClient) { }

  public getExpensesSummary(start: string, end: string): Observable<ExpensesSummary> {
    return this.httpClient.get<ExpensesSummary>(this.url, { params: {start, end} });
  }
}
