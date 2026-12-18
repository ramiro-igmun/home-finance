import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Observable, of } from 'rxjs';
import { map, startWith } from 'rxjs/operators';

@Component({
  selector: 'app-select-autocomplete',
  templateUrl: './select-autocomplete.component.html',
  styleUrls: ['./select-autocomplete.component.scss']
})
export class SelectAutocompleteComponent implements OnInit {
  @Input() options: string[] = [];
  @Input() placeholder: string = 'Select category';
  @Input() set initialValue(value: string) {
    this.valueControl.setValue(value || '');
  }
  @Output() optionSelected = new EventEmitter<string>();

  valueControl = new FormControl('');
  filteredOptions: Observable<string[]> = of([]);

  ngOnInit(): void {
    this.filteredOptions = this.valueControl.valueChanges.pipe(
      startWith(''),
      map(value => this.filterOptions(value || ''))
    );
  }

  private filterOptions(value: string): string[] {
    const filterValue = value.toLowerCase();
    return this.options.filter(option => option.toLowerCase().includes(filterValue));
  }

  onOptionSelected(value: string): void {
    this.optionSelected.emit(value);
  }

  clear(): void {
    this.valueControl.setValue('');
  }
}
