import type { Case } from './api';

/** Four made-up cases, the newest first. This afternoon the real ones come from the service. */
export const sampleCases: Case[] = [
  { caseId: 1049, returnNo: 'R-1002', issue: 'math error', status: 'open', openedOn: '2026-08-24', balanceDue: 180 },
  { caseId: 1045, returnNo: 'R-1002', issue: 'income mismatch', status: 'open', openedOn: '2026-07-06', balanceDue: 2400 },
  { caseId: 1043, returnNo: 'R-1001', issue: 'late filing', status: 'on hold', openedOn: '2026-06-09', balanceDue: 310.4 },
  { caseId: 1041, returnNo: 'R-1002', issue: 'late filing', status: 'closed', openedOn: '2026-05-04', balanceDue: 0 },
];
