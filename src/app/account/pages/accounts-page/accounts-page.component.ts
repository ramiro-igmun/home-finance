import { Component, OnInit } from '@angular/core';
import { AccountHttpService } from "../../service/account-http.service";
import { filter, Observable, of, shareReplay } from "rxjs";
import { MatDialog } from "@angular/material/dialog";
import { AccountModalComponent, AccountModalResult } from "../../components/account-modal/account-modal.component";
import { Account } from "../../model/Account";

@Component({
  selector: 'app-accounts-page',
  templateUrl: './accounts-page.component.html',
  styleUrls: ['./accounts-page.component.scss']
})
export class AccountsPageComponent implements OnInit {

  accounts$: Observable<Account[]> = of([]);

  constructor(
    private accountHttpService: AccountHttpService,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.populateTable();
  }

  populateTable(): void {
    this.accounts$ = this.accountHttpService.getAccounts().pipe(
      shareReplay(1)
    );
  }

  onDeleteAccount(id: number) {
    this.accountHttpService.deleteAccount(id).subscribe(_ => this.populateTable());
  }

  onAddAccount() {
    const dialogRef = this.dialog.open(AccountModalComponent, {
      data: { isEdit: false }
    });
    dialogRef.afterClosed().pipe(filter(result => !!result))
      .subscribe((result: AccountModalResult) => {
        this.accountHttpService.createAccount(result.name, result.type, result.color)
          .subscribe(_ => this.populateTable());
      });
  }

  onEditAccount(account: Account) {
    const dialogRef = this.dialog.open(AccountModalComponent, {
      data: { account, isEdit: true }
    });
    dialogRef.afterClosed().pipe(filter(result => !!result))
      .subscribe((result: AccountModalResult) => {
        this.accountHttpService.updateAccount(account.id, result.name, result.type, result.color)
          .subscribe(_ => this.populateTable());
      });
  }

  onColorChange({id, color}: {id: number; color: string}) {
    this.accounts$.subscribe(accounts => {
      const account = accounts.find(a => a.id === id);
      if (account) {
        this.accountHttpService.updateAccount(id, account.name, account.type, color)
          .subscribe(_ => this.populateTable());
      }
    });
  }
}
