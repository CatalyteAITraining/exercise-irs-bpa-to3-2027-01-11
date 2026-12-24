import { useState, type SubmitEvent } from 'react';
import { openCase, type Case } from './api';

interface CaseFormProps {
  /** Call this with the new case, after the service has opened it. */
  onOpened: (opened: Case) => void;
}

/** The form that opens a case. */
export default function CaseForm({ onOpened }: CaseFormProps) {
  const [returnNo, setReturnNo] = useState('');
  const [issue, setIssue] = useState('');
  const [balanceDue, setBalanceDue] = useState('');

  async function save(event: SubmitEvent) {
    event.preventDefault();
    const opened = await openCase({ returnNo, issue, balanceDue: Number(balanceDue) });
    onOpened(opened);
    setReturnNo('');
    setIssue('');
    setBalanceDue('');
  }

  return (
    <form onSubmit={save}>
      <label htmlFor="return-no">Return number</label>
      <input id="return-no" value={returnNo} onChange={(event) => setReturnNo(event.target.value)} />
      <label htmlFor="issue">Issue</label>
      <input id="issue" value={issue} onChange={(event) => setIssue(event.target.value)} />
      <label htmlFor="balance-due">Balance due</label>
      <input id="balance-due" value={balanceDue} onChange={(event) => setBalanceDue(event.target.value)} />
      <button type="submit">Open case</button>
    </form>
  );
}
