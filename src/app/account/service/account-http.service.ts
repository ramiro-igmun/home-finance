import { Injectable } from '@angular/core';
import { HttpClient } from "@angular/common/http";
import { map, Observable } from "rxjs";
import { Account, AccountType } from "../model/Account";

@Injectable({
  providedIn: 'root'
})
export class AccountHttpService {
  private readonly url = 'http://localhost:8080/api/v0/accounts';

  constructor(private httpClient: HttpClient) { }

  public getAccounts(): Observable<Account[]> {
    return this.httpClient.get<{accounts: Account[]}>(this.url).pipe(
      map(response => response.accounts)
    );
  }

  public createAccount(name: string, type: AccountType | null, color: string | null): Observable<Account> {
    return this.httpClient.post<Account>(this.url, { name, type, color });
  }

  public updateAccount(id: number, name: string, type: AccountType | null, color: string | null): Observable<Account> {
    return this.httpClient.put<Account>(`${this.url}/${id}`, { name, type, color });
  }

  public deleteAccount(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/${id}`);
  }
}
