import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Account } from "../../model/Account";

@Component({
  selector: 'app-accounts-table',
  templateUrl: './accounts-table.component.html',
  styleUrls: ['./accounts-table.component.scss']
})
export class AccountsTableComponent {
  @Input() accounts: Account[] = [];
  @Output() delete = new EventEmitter<number>();
  @Output() edit = new EventEmitter<Account>();
  @Output() colorChange = new EventEmitter<{id: number, color: string}>();
  columns = ['name', 'type', 'color', 'actions'];

  onDeleteAccount(id: number) {
    this.delete.emit(id);
  }

  onEditAccount(account: Account) {
    this.edit.emit(account);
  }

  onColorChange($event: Event, id: number) {
    this.colorChange.emit({id, color: ($event.target as any).value});
  }

  getTypeLabel(type: string | null): string {
    if (!type) return '';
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
