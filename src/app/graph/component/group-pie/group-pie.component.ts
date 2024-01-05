import {Component, EventEmitter, Output} from '@angular/core';
import {PeriodsService} from "../../../shared/services/periods.service";
import {GraphHttpService} from "../../services/graph-http.service";
import {Chart} from "chart.js/auto";
import {ChartType} from "chart.js";
import {map} from "rxjs";

@Component({
  selector: 'app-group-pie',
  templateUrl: './group-pie.component.html',
  styleUrls: ['./group-pie.component.scss']
})
export class GroupPieComponent {

  @Output() renderComplete = new EventEmitter<void>();
  private chart: Chart<ChartType, { x: string; y: number }[], unknown> | undefined;

  constructor(private graphHttpService: GraphHttpService,
              private periodsService: PeriodsService) {
    this.periodsService.selectedPeriod.subscribe(({start, end}) =>
      this.loadGraphicData(start, end));
  }

  private loadGraphicData(start: string, end: string) {
    this.graphHttpService.getGroupPieData(start, end).pipe(
      map(value => value.data)
    ).subscribe(data => {
      this.chart?.destroy();
      // noinspection TypeScriptValidateTypes
      this.chart = new Chart('group-pie',
        {
          type: 'doughnut',
          data,
          options: {
            animation: {
              onComplete: () => this.renderComplete.emit()
            },
            plugins: {
              legend: {
                position: 'bottom',
                labels: {
                  usePointStyle: true,
                  font: {
                    size: 14
                  }
                }
              }
            }
          }
        })
    })
  }
}
