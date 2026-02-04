import {Component, EventEmitter, Output} from '@angular/core';
import {FilterService} from "../../../shared/services/filter.service";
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
              private filterService: FilterService) {
    this.filterService.filter.subscribe(({timePeriod: {start, end}, exclusions}) =>
      this.loadGraphicData(start, end, exclusions));
  }

  private loadGraphicData(start: string, end: string, exclusions: string[] = []) {
    this.graphHttpService.getGroupPieData(start, end, exclusions).pipe(
      map(value => value.data)
    ).subscribe(data => {
      this.chart?.destroy();
      // noinspection TypeScriptValidateTypes
      this.chart = new Chart('group-pie',
        {
          type: 'doughnut',
          data,
          options: {
            maintainAspectRatio: true,
            aspectRatio: 1,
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
