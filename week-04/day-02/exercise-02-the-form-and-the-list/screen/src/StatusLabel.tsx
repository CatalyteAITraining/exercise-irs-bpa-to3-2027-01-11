import type { CaseStatus } from './api';
import { STATUS_CLASS } from './statusClass';

interface StatusLabelProps {
  status: CaseStatus;
}

/** A case's status, as a word on its colour. */
export default function StatusLabel({ status }: StatusLabelProps) {
  return <span className={STATUS_CLASS[status]}>{status}</span>;
}
