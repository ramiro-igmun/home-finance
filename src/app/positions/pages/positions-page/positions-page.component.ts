import {Component, OnInit} from '@angular/core';
import {
  BehaviorSubject,
  combineLatest,
  map,
  Observable,
  of,
  shareReplay
} from "rxjs";
import {Position, PositionType} from "../../model/Position";
import {PositionHttpService} from "../../services/position-http.service";
import {MatDialog} from "@angular/material/dialog";
import {CategoryHttpService} from "../../../category/service/category-http.service";
import {PositionService} from "../../services/position.service";
import {ImportModalComponent} from '../../components/import-modal/import-modal.component';
import {MatCheckboxChange} from "@angular/material/checkbox";

@Component({
  selector: 'app-positions-page',
  templateUrl: './positions-page.component.html',
  styleUrls: ['./positions-page.component.scss']
})
export class PositionsPageComponent implements OnInit {
  positions$: Observable<Position[]> = of([]);
  categories$: Observable<string[]> = of([]);
  expenses$: Observable<number> = of(1);
  income$: Observable<number> = of(1);
  filterOthers$: BehaviorSubject<boolean> = new BehaviorSubject(false);

  constructor(private positionService: PositionService,
              private positionHttpService: PositionHttpService,
              private categoryHttpService: CategoryHttpService,
              private dialog: MatDialog) {
  }

  ngOnInit(): void {
    this.populatePositions();
    this.categories$ = this.categoryHttpService.getCategories().pipe(
      map(group => group.flatMap(element => element.subCategories)),
      shareReplay(1)
    );
  }

  populatePositions() {
    this.positions$ = combineLatest([
      this.positionService.positions,
      this.filterOthers$
    ]).pipe(
      map(([positions, filterOthers]) =>
        filterOthers ? positions.filter(position => position.category === 'OTHER') : positions
      ),
      shareReplay(1)
    );
    this.expenses$ = this.positions$.pipe(
      map(positions => positions
        .filter(position => position.type == PositionType.EXPENSE)
        .map(position => position.amount)
        .reduce((val, acc) => val + acc, 0)
      )
    );
    this.income$ = this.positions$.pipe(
      map(positions => positions
        .filter(position => position.type == PositionType.INCOME)
        .map(position => position.amount)
        .reduce((val, acc) => val + acc, 0)
      )
    );
  }

  filterPositions(event: MatCheckboxChange) {
    this.filterOthers$.next(event.checked);
  }

  onSelectCategory({category, description}: {category:string , description: string}) {
    this.positionHttpService.assignCategory({tag: category, description}).subscribe(_ => {
      this.positionService.loadPositions();
      this.populatePositions();
    })
  }

  openImportModal(): void {
    this.dialog.open(ImportModalComponent, {
      width: '500px'
    });
  }
}
