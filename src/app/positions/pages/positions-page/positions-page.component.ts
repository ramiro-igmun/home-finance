import {Component, OnInit, ViewChild} from '@angular/core';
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
import {PositionTableComponent} from "../../components/position-list/position-table.component";
import {SelectAutocompleteComponent} from "../../../shared/components/select-autocomplete/select-autocomplete.component";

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
  categoryFilter$: BehaviorSubject<string | null> = new BehaviorSubject<string | null>(null);
  descriptionFilter$: BehaviorSubject<string> = new BehaviorSubject<string>('');
  selectedCategoryFilter: string | null = null;
  descriptionFilterValue: string = '';
  displayedPositions: Position[] = [];

  @ViewChild('positionTable') positionTable!: PositionTableComponent;
  @ViewChild('categoryFilter') categoryFilter!: SelectAutocompleteComponent;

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
      this.filterOthers$,
      this.categoryFilter$,
      this.descriptionFilter$
    ]).pipe(
      map(([positions, filterOthers, categoryFilter, descriptionFilter]) => {
        let filtered = positions;
        if (filterOthers) {
          filtered = filtered.filter(position => position.category === 'OTHER');
        }
        if (categoryFilter) {
          filtered = filtered.filter(position => position.category === categoryFilter);
        }
        if (descriptionFilter && descriptionFilter.trim()) {
          const filterLower = descriptionFilter.toLowerCase();
          filtered = filtered.filter(position => 
            position.description.toLowerCase().includes(filterLower)
          );
        }
        this.displayedPositions = filtered;
        return filtered;
      }),
      shareReplay(1)
    );
    this.expenses$ = this.positionService.positions.pipe(
      map(positions => {
        const expenses = positions.filter(position => position.type == PositionType.EXPENSE);
        return expenses.reduce((sum, p) => sum + p.amount, 0);
      }),
      shareReplay(1)
    );
    this.income$ = this.positionService.positions.pipe(
      map(positions => {
        const income = positions.filter(position => position.type == PositionType.INCOME);
        return income.reduce((sum, p) => sum + p.amount, 0);
      }),
      shareReplay(1)
    );
  }

  filterPositions(event: MatCheckboxChange) {
    this.filterOthers$.next(event.checked);
  }

  onCategoryFilterSelected(category: string) {
    this.selectedCategoryFilter = category;
    this.categoryFilter$.next(category);
  }

  clearCategoryFilter() {
    this.selectedCategoryFilter = null;
    this.categoryFilter$.next(null);
    this.categoryFilter.clear();
  }

  onDescriptionFilterChange(value: string) {
    this.descriptionFilterValue = value;
    this.descriptionFilter$.next(value);
  }

  clearDescriptionFilter() {
    this.descriptionFilterValue = '';
    this.descriptionFilter$.next('');
  }

  onSelectCategory({category, description}: {category: string, description: string}) {
    this.positionTable.updateCategory(description, category);

    this.positionHttpService.assignCategory({tag: category, description}).subscribe({
      next: () => {
        this.positionService.loadPositions();
      },
      error: () => {
        this.positionService.loadPositions();
        this.populatePositions();
      }
    });
  }

  onCategoryUpdated({description, category}: { description: string, category: string }): void {
    if (this.filterOthers$.value && category !== 'OTHER') {
      this.positionTable.removePositionsByDescription(description);
    }
  }

  onDescriptionUpdated({id, newDescription}: { id: number, newDescription: string }): void {
    this.positionHttpService.updateDescription({id, newDescription}).subscribe({
      next: () => {
        this.positionService.loadPositions();
      },
      error: () => {
        this.positionService.loadPositions();
        this.populatePositions();
      }
    });
  }

  onPositionDeleted(id: number): void {
    this.positionTable.removePositionById(id);
    this.positionHttpService.deletePosition(id).subscribe({
      next: () => {
        this.positionService.loadPositions();
      },
      error: () => {
        this.positionService.loadPositions();
        this.populatePositions();
      }
    });
  }

  openImportModal(): void {
    this.dialog.open(ImportModalComponent, {
      width: '500px'
    });
  }
}
