import {Injectable} from '@angular/core';
import {GraphHttpService} from "../../graph/services/graph-http.service";
import {
  BehaviorSubject,
  filter,
  map,
  merge,
  Observable,
  of,
  scan,
  shareReplay,
  startWith, tap
} from "rxjs";

export interface TimePeriod {
  name: string;
  start: string;
  end: string;
}

export interface Filter {
  timePeriod: TimePeriod;
  exclusions: string[];
}

@Injectable({
  providedIn: 'root'
})
export class FilterService {

  private periodList: TimePeriod[] = [];
  private readonly periodList$: Observable<TimePeriod[]> = of([]);
  private selectedPeriod$ = new BehaviorSubject<TimePeriod>({name: '', start: '', end: ''});
  private excludedCategories$ = new BehaviorSubject<string[]>([]);
  private readonly filter$: Observable<Filter> = of({} as Filter);

  constructor(private graphHttpService: GraphHttpService) {
    this.periodList$ = this.graphHttpService.getPeriods().pipe(
      map(value => value.timePeriodList),
      tap(periodList => this.periodList = periodList),
      shareReplay(1)
    );
    this.filter$ = merge(
      this.selectedPeriod$.pipe(
        map(timePeriod => ({timePeriod}))
      ),
      this.excludedCategories$.pipe(
        map(exclusions => ({exclusions}))
      )
    ).pipe(
      scan((acc, val) => ({...acc, ...val}), {} as Filter),
    );

  }

  public get periods(): Observable<TimePeriod[]> {
    return this.periodList$.pipe(
      filter(list => !!list.length)
    );
  }

  public get selectedPeriod(): Observable<TimePeriod> {
    return this.selectedPeriod$.asObservable().pipe(
      filter(period => !!period.name)
    );
  }

  public changeSelectedPeriod(period: TimePeriod) {
    this.selectedPeriod$.next(period);
  }

  public get excludedCategories(): Observable<string[]> {
    return this.excludedCategories$.asObservable();
  }

  public changeExcludedCategories(excludedCategories: string[]) {
    this.excludedCategories$.next(excludedCategories);
  }

  public get filter(): Observable<Filter> {
    return this.filter$.pipe(
      filter(filter => !!filter.timePeriod.name)
    );
  }

  public fromName(name: string) {
    const year = this.selectedPeriod$.getValue().name.split(' ')[0] || "";
    if (name === 'DECEMBER') console.log(this.periodList)
    const period = this.periodList.filter(period =>
      period.name === `${year} ${name}`
    )[0];
    if (!period) {
      return {beginDate: new Date(), endDate: new Date()};
    }
    return {beginDate: new Date(period.start), endDate: new Date(period.end)}
  }

  public isMonth(timePeriod: TimePeriod): boolean {
    return timePeriod.name.length > 4;
  }

}
