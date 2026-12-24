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

/** What has been paid on one case. */
export interface PaymentSummary {
  caseId: number;
  payments: number;
  paid: number;
  lastPostedOn: string | null;
}

/** The service answered, and said no. */
export class Refusal extends Error {
  status: number;
  /** The service's own word for the reason, such as RETURN_NOT_FOUND. */
  code: string;
  /** The names of the fields that broke a rule. Empty when the refusal is not about a field. */
  fields: (keyof NewCase)[];

  constructor(status: number, code = '', fields: (keyof NewCase)[] = []) {
    super(`The service answered ${status} ${code}`);
    this.status = status;
    this.code = code;
    this.fields = fields;
  }
}

async function send(path: string, token: string, options: RequestInit = {}): Promise<Response> {
  // With no answer at all, fetch itself throws an error, which is not a Refusal.
  const response = await fetch(path, {
    ...options,
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Refusal(response.status, problem.code, problem.fields);
  }
  return response;
}

/** The cases whose issue holds this text, the newest first. An empty text gives every case. The signal can stop the call. */
export async function listCases(token: string, text = '', signal?: AbortSignal): Promise<Case[]> {
  const path = text ? `/api/cases?issue=${encodeURIComponent(text)}` : '/api/cases';
  return (await send(path, token, { signal })).json();
}

/** Opens a case. The answer is the new case, with the number that the service gave it. */
export async function openCase(token: string, newCase: NewCase): Promise<Case> {
  return (await send('/api/cases', token, { method: 'POST', body: JSON.stringify(newCase) })).json();
}

/** Closes a case. The answer is the case as it is afterwards. */
export async function closeCase(token: string, caseId: number): Promise<Case> {
  return (await send(`/api/cases/${caseId}/closing`, token, { method: 'POST' })).json();
}

/** What has been paid on a case. */
export async function paymentsOf(token: string, caseId: number): Promise<PaymentSummary> {
  return (await send(`/api/cases/${caseId}/payments`, token)).json();
}
