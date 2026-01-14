import {Component} from '@angular/core';
import {PositionHttpService} from "../../../positions/services/position-http.service";
import {Balance} from "../../../shared/model/Balance";
import {TimePeriod, FilterService} from "../../../shared/services/filter.service";
import {Observable, shareReplay, switchMap} from "rxjs";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-balance',
  templateUrl: './balance.component.html',
  styleUrls: ['./balance.component.scss']
})
export class BalanceComponent {

  balance$: Observable<Balance>;

  constructor(positionHttpService: PositionHttpService,
              filterService:FilterService) {
    const filter$ = filterService.filter.pipe(takeUntilDestroyed());
    this.balance$ = filter$.pipe(
      switchMap(({timePeriod: {start, end}, exclusions}) =>
        positionHttpService.getBalance(start, end, exclusions)),
      shareReplay(1)
    );
  }

}
