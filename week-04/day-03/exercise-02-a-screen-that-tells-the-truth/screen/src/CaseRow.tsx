import type { Case } from './api';
import StatusLabel from './StatusLabel';

interface CaseRowProps {
  deskCase: Case;
}

/** One case, as one row of the table. */
export default function CaseRow({ deskCase }: CaseRowProps) {
  return (
    <tr>
      <td>{deskCase.caseId}</td>
      <td>{deskCase.returnNo}</td>
      <td>{deskCase.issue}</td>
      <td><StatusLabel status={deskCase.status} /></td>
      <td>{deskCase.openedOn}</td>
      <td>{deskCase.balanceDue.toFixed(2)}</td>
    </tr>
  );
}
