import { useState, type SubmitEvent } from 'react';
import { openCase, Refusal, type Case, type NewCase } from './api';
import { isAmount } from './amount';
import Field from './Field';

/** What each field says when it is wrong. */
const MESSAGES = {
  returnNo: 'Give the return number.',
  issue: 'Give the issue.',
  balanceDue: 'Give an amount from 0.00 to 500000.00, with at most two digits after the point.',
};

/** A message for each field that is wrong. A field that is right has none. */
type Errors = { [field in keyof NewCase]?: string };

interface CaseFormProps {
  /** Call this with the new case, after the service has opened it. */
  onOpened: (opened: Case) => void;
}

/** The form that opens a case. */
export default function CaseForm({ onOpened }: CaseFormProps) {
  const [returnNo, setReturnNo] = useState('');
  const [issue, setIssue] = useState('');
  const [balanceDue, setBalanceDue] = useState('');
  const [errors, setErrors] = useState<Errors>({});
  // Supplied. The sentence for every failure that belongs to no field. Empty when there is none.
  const [failure, setFailure] = useState('');

  async function save(event: SubmitEvent) {
    event.preventDefault();
    const found: Errors = {};
    if (!returnNo.trim()) found.returnNo = MESSAGES.returnNo;
    if (!issue.trim()) found.issue = MESSAGES.issue;
    if (!isAmount(balanceDue) || Number(balanceDue) > 500000) found.balanceDue = MESSAGES.balanceDue;
    setErrors(found);
    setFailure('');
    if (found.returnNo || found.issue || found.balanceDue) return;

    try {
      const opened = await openCase({ returnNo, issue, balanceDue: Number(balanceDue) });
      onOpened(opened);
      setReturnNo('');
      setIssue('');
      setBalanceDue('');
    } catch (error) {
      if (error instanceof Refusal && error.code === 'RETURN_NOT_FOUND') {
        setErrors({ returnNo: 'The desk has no return with this number.' });
      } else if (error instanceof Refusal && error.fields.length > 0) {
        // Supplied. The service names the fields that broke a rule, so each of them gets its message.
        const refused: Errors = {};
        for (const field of error.fields) refused[field] = MESSAGES[field];
        setErrors(refused);
      } else {
        setFailure('The case may not have been opened. What you typed is still here.');
      }
    }
  }

  return (
    <form onSubmit={save}>
      <Field id="return-no" label="Return number" value={returnNo} onChange={setReturnNo} error={errors.returnNo} />
      <Field id="issue" label="Issue" value={issue} onChange={setIssue} error={errors.issue} />
      <Field id="balance-due" label="Balance due" value={balanceDue} onChange={setBalanceDue} error={errors.balanceDue} />
      <button type="submit">Open case</button>
      {failure && <p role="alert" className="error">{failure}</p>}
    </form>
  );
}
