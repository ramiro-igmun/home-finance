import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {MonthlySummary} from "../model/ExpenseSummary";

@Injectable({
  providedIn: 'root'
})
export class ExpensesSummaryHttpService {
  private readonly url = 'http://localhost:8080/api/v0/summary'

  constructor(private httpClient: HttpClient) { }
  public getExpenseSummary(year: string, exclusions: string[] = []): Observable<MonthlySummary> {
    return this.httpClient.get<MonthlySummary>(`${this.url}/expenses`, { params: {year, exclusions}});
  }

  public getIncomeSummary(year: string, exclusions: string[] = []): Observable<MonthlySummary> {
    return this.httpClient.get<MonthlySummary>(`${this.url}/income`, { params: {year, exclusions}});
  }
}
