import {Component} from '@angular/core';
import {TimePeriod, FilterService} from "../../services/filter.service";
import {map, Observable, of, tap} from "rxjs";
import {FormControl} from "@angular/forms";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-select-period',
  templateUrl: './select-period.component.html',
  styleUrls: ['./select-period.component.scss']
})
export class SelectPeriodComponent {

  options$: Observable<TimePeriod[]> = of([]);
  selectControl = new FormControl();

  constructor(private periodsService: FilterService) {
    this.options$ = this.periodsService.periods.pipe(
      map(periods => periods.filter(period => period.name.length === 4)),
      tap(periods => {
        // Select the last (most recent) period by default
        const lastPeriod = periods[periods.length - 1];
        if (lastPeriod) {
          this.selectControl.setValue(lastPeriod, { emitEvent: false });
          this.periodsService.changeSelectedPeriod(lastPeriod);
        }
      })
    );
    this.selectControl.valueChanges.pipe(
      takeUntilDestroyed()
    ).subscribe(value => this.periodsService.changeSelectedPeriod(value));
  }
}
