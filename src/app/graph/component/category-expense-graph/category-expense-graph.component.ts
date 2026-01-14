import {Component, EventEmitter, Output} from '@angular/core';
import {Chart} from "chart.js/auto";
import {PositionType} from "../../../positions/model/Position";
import {GraphHttpService} from "../../services/graph-http.service";
import {FilterService} from "../../../shared/services/filter.service";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {map} from "rxjs";
import {ChartType, LegendItem} from "chart.js";
import autocolors from 'chartjs-plugin-autocolors'
@Component({
  selector: 'app-category-expense-graph',
  templateUrl: './category-expense-graph.component.html',
  styleUrls: ['./category-expense-graph.component.scss']
})
export class CategoryExpenseGraphComponent {

  @Output() dataFilter = new EventEmitter<{type?: PositionType, date?: string}>();
  @Output() renderComplete = new EventEmitter<void>();
  private chart: Chart<ChartType, { x: string; y: number }[], unknown> | undefined;

  constructor(private graphHttpService: GraphHttpService,
              private filterService: FilterService) {
    this.filterService.filter.pipe(
      takeUntilDestroyed(),
    ).subscribe(({exclusions, timePeriod: {start, end}}) =>
      this.loadGraphicData(start, end, exclusions));
  }

  loadGraphicData(beginDate: string, endDate: string, exclusions: string[] = []) {
    this.graphHttpService.getExpenseData(beginDate, endDate, exclusions)
      .pipe(
        map(value => value.data)
      )
      .subscribe(data => {
        this.chart?.destroy();
        // noinspection TypeScriptValidateTypes
        this.chart = new Chart('expense',
          {
            type: 'bar',
            data,
            options: {
              scales: {
                x: {
                  stacked: true,
                  type: 'time',
                  time: {
                    unit: 'month',
                    round: 'month',
                    tooltipFormat: 'MMMM',
                    displayFormats: {month: 'MMMM'}
                  }
                },
                y: {
                  stacked: true
                }
              },
              animation: {
                onComplete: () => this.renderComplete.emit()
              },
              plugins: {
                legend: {
                  labels: {
                    font: {
                      size: 9
                    },
                    boxWidth: 10
                  }
                }
              }
            },
          });
      });
  }
}
