/** The words that a case's status can be. No other text fits this type. */
export type CaseStatus = 'open' | 'on hold' | 'closed';

/** One case, as the service answers it. */
export interface Case {
  caseId: number;
  returnNo: string;
  issue: string;
  status: CaseStatus;
  openedOn: string;
  balanceDue: number;
}
