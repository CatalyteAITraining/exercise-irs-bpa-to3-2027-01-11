import { useState, type SyntheticEvent } from 'react';
import { openCase, type Case } from './api';
import Field from './Field';

interface CaseFormProps {
  /** Call this with the new case, after the service has opened it. */
  onOpened: (opened: Case) => void;
}

/** The form that opens a case. */
export default function CaseForm({ onOpened }: CaseFormProps) {
  const [returnNo, setReturnNo] = useState('');
  const [issue, setIssue] = useState('');
  const [balanceDue, setBalanceDue] = useState('');
  // The message at each field that is wrong. A field that is right has none.
  const [errors, setErrors] = useState<{ returnNo?: string; issue?: string }>({});

  async function save(event: SyntheticEvent) {
    event.preventDefault();
    const found: typeof errors = {};
    if (!returnNo.trim()) found.returnNo = 'Give the return number.';
    if (!issue.trim()) found.issue = 'Give the issue.';
    setErrors(found);
    if (found.returnNo || found.issue) return;

    const opened = await openCase({ returnNo, issue, balanceDue: Number(balanceDue) });
    onOpened(opened);
    setReturnNo('');
    setIssue('');
    setBalanceDue('');
  }

  return (
    <form onSubmit={save}>
      <Field id="return-no" label="Return number" value={returnNo} onChange={setReturnNo} error={errors.returnNo} />
      <Field id="issue" label="Issue" value={issue} onChange={setIssue} error={errors.issue} />
      <Field id="balance-due" label="Balance due" value={balanceDue} onChange={setBalanceDue} />
      <div className="button" onClick={save}>Open case</div>
    </form>
  );
}
