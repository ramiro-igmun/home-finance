import {ChartType} from "chart.js";

export interface ObjectData {
  labels?: string[];
  datasets: {
    data: {x: string, y: number}[];
    label: string;
    type: ChartType;
    backgroundColor?: string;
    yAxisID?: string;
  }[];
}
