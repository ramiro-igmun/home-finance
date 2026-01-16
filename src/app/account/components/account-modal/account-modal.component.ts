import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from "@angular/material/dialog";
import { Account, AccountType } from "../../model/Account";

export interface AccountModalData {
  account?: Account;
  isEdit: boolean;
}

export interface AccountModalResult {
  name: string;
  type: AccountType | null;
  color: string | null;
}

@Component({
  selector: 'app-account-modal',
  templateUrl: './account-modal.component.html',
  styleUrls: ['./account-modal.component.scss']
})
export class AccountModalComponent {
  name: string = '';
  type: AccountType | null = null;
  color: string = '#808080';
  isEdit: boolean = false;

  accountTypes = Object.values(AccountType);

  constructor(
    public dialogRef: MatDialogRef<AccountModalComponent>,
    @Inject(MAT_DIALOG_DATA) public data: AccountModalData
  ) {
    if (data?.account) {
      this.name = data.account.name;
      this.type = data.account.type;
      this.color = data.account.color || '#808080';
      this.isEdit = data.isEdit;
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  getResult(): AccountModalResult {
    return {
      name: this.name,
      type: this.type,
      color: this.color
    };
  }

  getTypeLabel(type: AccountType): string {
    const labels: {[key: string]: string} = {
      'CHECKING': 'Checking',
      'SAVINGS': 'Savings',
      'CREDIT_CARD': 'Credit Card',
      'CASH': 'Cash',
      'INVESTMENT': 'Investment'
    };
    return labels[type] || type;
  }
}
