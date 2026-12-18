import { Component, OnInit } from '@angular/core';
import { MatDialogRef } from '@angular/material/dialog';
import { PositionHttpService, ImportResponse } from '../../services/position-http.service';
import { PositionService } from '../../services/position.service';
import { AccountHttpService } from '../../../account/service/account-http.service';
import { Account, AccountType } from '../../../account/model/Account';

@Component({
  selector: 'app-import-modal',
  templateUrl: './import-modal.component.html',
  styleUrls: ['./import-modal.component.scss']
})
export class ImportModalComponent implements OnInit {
  selectedFile: File | null = null;
  selectedAccount: string = '';
  newAccountName: string = '';
  importType: 'account' | 'card' = 'account';
  accounts: Account[] = [];
  loading = false;
  loadingAccounts = true;
  result: ImportResponse | null = null;
  error = false;
  useNewAccount = false;

  constructor(
    private dialogRef: MatDialogRef<ImportModalComponent>,
    private positionHttpService: PositionHttpService,
    private positionService: PositionService,
    private accountHttpService: AccountHttpService
  ) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.loadingAccounts = true;
    this.accountHttpService.getAccounts().subscribe({
      next: (accounts) => {
        this.accounts = accounts.filter(a => a.type !== AccountType.CREDIT_CARD);
        this.loadingAccounts = false;
      },
      error: () => {
        this.accounts = [];
        this.loadingAccounts = false;
      }
    });
  }

  get effectiveAccountName(): string {
    return this.useNewAccount ? this.newAccountName : this.selectedAccount;
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
  }

  onImport(): void {
    const accountName = this.effectiveAccountName;
    if (!this.selectedFile || !accountName) return;

    this.loading = true;
    this.error = false;
    this.result = null;

    const observable$ = this.importType === 'account'
      ? this.positionHttpService.importAccountMovements(this.selectedFile, accountName)
      : this.positionHttpService.importCardMovements(this.selectedFile, accountName);

    observable$.subscribe({
      next: (result) => {
        this.loading = false;
        this.result = result;
        this.positionService.loadPositions();
        if (this.useNewAccount) {
          this.loadAccounts();
        }
      },
      error: () => {
        this.loading = false;
        this.error = true;
      }
    });
  }

  canImport(): boolean {
    return !!this.selectedFile && !!this.effectiveAccountName && !this.loading;
  }
}
