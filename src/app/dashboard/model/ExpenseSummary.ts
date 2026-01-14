export interface MonthlySummary {
  year: number;
  summary: CategorySummary[];
}

export interface CategorySummary {
  isGroup: boolean;
  category: string;
  color: string;
  january: number;
  february: number;
  march: number;
  april: number;
  may: number;
  june: number;
  july: number;
  august: number;
  september: number;
  october: number;
  november: number;
  december: number;
  monthlyAverage: number;
  total: number;
}
