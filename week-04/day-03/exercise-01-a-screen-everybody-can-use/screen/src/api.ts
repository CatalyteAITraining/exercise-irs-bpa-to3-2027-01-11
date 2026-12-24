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

/** What you send to open a case. */
export interface NewCase {
  returnNo: string;
  issue: string;
  balanceDue: number;
}

async function send(path: string, options: RequestInit = {}): Promise<Response> {
  const response = await fetch(path, { ...options, headers: { 'Content-Type': 'application/json' } });
  // fetch does not count an answer like 400 or 500 as a failure, so we do.
  if (!response.ok) throw new Error(`The service answered ${response.status}`);
  return response;
}

/** Every case of the desk, the newest first. */
export async function listCases(): Promise<Case[]> {
  return (await send('/api/cases')).json();
}

/** Opens a case. The answer is the new case, with the number that the service gave it. */
export async function openCase(newCase: NewCase): Promise<Case> {
  return (await send('/api/cases', { method: 'POST', body: JSON.stringify(newCase) })).json();
}
