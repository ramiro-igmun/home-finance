export interface ExpensesSummary {
  start: Date;
  end: Date;
  total: number;
  monthlyAverage: number;
  groups: GroupSummary[];
}

export interface GroupSummary {
  group: Category;
  total: number;
  monthlyAverage: number;
  categories: CategorySummary[];
}

export interface CategorySummary {
  category: Category;
  total: number;
  monthlyAverage: number;
}

interface Category {
  tag: string;
  color: string;
}
