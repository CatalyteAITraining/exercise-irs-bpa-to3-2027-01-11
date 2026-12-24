import type { Case } from './api';
import StatusLabel from './StatusLabel';

interface CaseRowProps {
  deskCase: Case;
  onClose: (caseId: number) => void;
  onPayments: (caseId: number) => void;
}

/** One case, as one row of the table. */
export default function CaseRow({ deskCase, onClose, onPayments }: CaseRowProps) {
  return (
    <tr>
      <td>{deskCase.caseId}</td>
      <td>{deskCase.returnNo}</td>
      <td>{deskCase.issue}</td>
      <td><StatusLabel status={deskCase.status} /></td>
      <td>{deskCase.openedOn}</td>
      <td>{deskCase.balanceDue.toFixed(2)}</td>
      <td>
        <button type="button" aria-label={`Payments of case ${deskCase.caseId}`} onClick={() => onPayments(deskCase.caseId)}>Payments</button>{' '}
        {deskCase.status === 'open' && (
          <button type="button" aria-label={`Close case ${deskCase.caseId}`} onClick={() => onClose(deskCase.caseId)}>Close</button>
        )}
      </td>
    </tr>
  );
}
