import {Component, EventEmitter, Input, Output, OnChanges, SimpleChanges} from '@angular/core';
import {TableVirtualScrollDataSource} from 'ng-table-virtual-scroll';
import {Position} from "../../model/Position";

@Component({
  selector: 'app-position-table',
  templateUrl: './position-table.component.html',
  styleUrls: ['./position-table.component.scss']
})
export class PositionTableComponent implements OnChanges {
  @Input() positions: Position[] = [];
  @Input() categories: string[] = [];
  @Output() categorySelected = new EventEmitter<{category: string, description: string}>();
  @Output() categoryUpdated = new EventEmitter<{description: string, category: string}>();
  @Output() descriptionUpdated = new EventEmitter<{id: number, newDescription: string}>();
  @Output() positionDeleted = new EventEmitter<number>();
  editingDescriptionId: number | null = null;
  columns = ['date', 'amount', 'description', 'group', 'category', 'type', 'actions'];
  dataSource = new TableVirtualScrollDataSource<Position>([]);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['positions']) {
      this.dataSource.data = this.positions;
    }
  }

  updateCategory(description: string, category: string): void {
    const updatedPositions = this.dataSource.data.map(position => {
      if (position.description === description) {
        return new Position({
          amount: position.amount,
          category: category,
          categoryGroup: position.categoryGroup,
          date: position.date,
          description: position.description,
          type: position.type,
          accountId: position.accountId,
          accountName: position.accountName
        });
      }
      return position;
    });
    this.dataSource.data = updatedPositions;
    this.categoryUpdated.emit({ description, category });
  }

  removePositionsByDescription(description: string): void {
    const updatedPositions = this.dataSource.data.filter(p => p.description !== description);
    this.dataSource.data = updatedPositions;
  }

  removePositionById(id: number): void {
    const updatedPositions = this.dataSource.data.filter(p => p.id !== id);
    this.dataSource.data = updatedPositions;
  }

  onCategorySelected(category: string, description: string) {
    this.categorySelected.emit({category, description});
  }

  startEditingDescription(id: number | undefined) {
    if (id !== undefined) {
      this.editingDescriptionId = id;
    }
  }

  updateDescription(id: number | undefined, newDescription: string) {
    if (id !== undefined && newDescription.trim()) {
      const position = this.dataSource.data.find(p => p.id === id);
      if (position && position.description !== newDescription.trim()) {
        const updatedPositions = this.dataSource.data.map(p => {
          if (p.id === id) {
            return new Position({
              id: p.id,
              amount: p.amount,
              category: p.category,
              categoryGroup: p.categoryGroup,
              date: p.date,
              description: newDescription.trim(),
              type: p.type,
              accountId: p.accountId,
              accountName: p.accountName
            });
          }
          return p;
        });
        this.dataSource.data = updatedPositions;
        this.descriptionUpdated.emit({ id, newDescription: newDescription.trim() });
      }
    }
    this.editingDescriptionId = null;
  }

  onDescriptionKeydown(event: KeyboardEvent, id: number | undefined, newDescription: string) {
    if (event.key === 'Enter') {
      this.updateDescription(id, newDescription);
    } else if (event.key === 'Escape') {
      this.editingDescriptionId = null;
    }
  }

  trackByFn(index: number, item: Position): string {
    return `${item.date}-${item.description}-${item.amount}`;
  }

  onDelete(id: number | undefined): void {
    if (id !== undefined) {
      this.positionDeleted.emit(id);
    }
  }
}
