import type { Case } from './api';

interface CaseFormProps {
  /** Call this with the new case, after the service has opened it. */
  onOpened: (opened: Case) => void;
}

/** The form that opens a case. */
export default function CaseForm({ onOpened }: CaseFormProps) {
  return (
    <form>
      <label htmlFor="return-no">Return number</label>
      <input id="return-no" />
      <label htmlFor="issue">Issue</label>
      <input id="issue" />
      <label htmlFor="balance-due">Balance due</label>
      <input id="balance-due" />
      <button type="submit">Open case</button>
    </form>
  );
}
