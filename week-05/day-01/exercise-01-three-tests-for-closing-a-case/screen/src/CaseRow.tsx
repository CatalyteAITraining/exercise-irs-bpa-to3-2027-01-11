import type { Case } from './api';
import StatusLabel from './StatusLabel';

interface CaseRowProps {
  deskCase: Case;
  onClose: (caseId: number) => void;
}

/** One case, as one row of the table. */
export default function CaseRow({ deskCase, onClose }: CaseRowProps) {
  return (
    <tr>
      <td>{deskCase.caseId}</td>
      <td>{deskCase.returnNo}</td>
      <td>{deskCase.issue}</td>
      <td><StatusLabel status={deskCase.status} /></td>
      <td>{deskCase.openedOn}</td>
      <td>{deskCase.balanceDue.toFixed(2)}</td>
      <td>
        {deskCase.status === 'open' && (
          <button type="button" aria-label={`Close case ${deskCase.caseId}`} onClick={() => onClose(deskCase.caseId)}>Close</button>
        )}
      </td>
    </tr>
  );
}
