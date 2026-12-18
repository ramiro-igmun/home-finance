export interface PositionInt {
  readonly id?: number;
  readonly date?: Date;
  readonly amount?: number;
  readonly description?: string;
  readonly category?: string;
  readonly categoryGroup?: string;
  readonly type?: PositionType;
  readonly accountId?: number;
  readonly accountName?: string;
}
export class Position implements PositionInt {

  readonly id: number | undefined;
  readonly amount: number = 0;
  readonly category: string = '';
  readonly categoryGroup: string = '';
  readonly date: Date = new Date();
  readonly description: string = '';
  readonly type: PositionType = PositionType.INCOME;
  readonly accountId: number | undefined;
  readonly accountName: string = '';
  constructor(positionInt?: PositionInt) {
    this.id = positionInt?.id;
    this.amount = Number(positionInt?.amount);
    this.category = positionInt?.category || '';
    this.categoryGroup = positionInt?.categoryGroup || '';
    this.date = new Date(positionInt?.date || '2023');
    this.description = positionInt?.description || '';
    this.type = PositionType[positionInt?.type || PositionType.INCOME];
    this.accountId = positionInt?.accountId;
    this.accountName = positionInt?.accountName || '';
  }
}

export enum PositionType {
  EXPENSE = 'EXPENSE',
  INCOME = 'INCOME'
}
