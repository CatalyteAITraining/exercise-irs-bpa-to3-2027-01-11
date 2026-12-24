import type { Case } from './api';
import CaseRow from './CaseRow';

interface CaseTableProps {
  cases: Case[];
  /** Call this with the number of the case to close. */
  onClose: (caseId: number) => void;
}

/** The desk's cases, or one line when there are none. */
export default function CaseTable({ cases, onClose }: CaseTableProps) {
  if (cases.length === 0) {
    return <p>The desk has no cases.</p>;
  }
  return (
    <div className="wide">
      <table>
        <thead>
          <tr>
            <th>Case</th>
            <th>Return</th>
            <th>Issue</th>
            <th>Status</th>
            <th>Opened</th>
            <th>Balance due</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {cases.map((deskCase) => <CaseRow key={deskCase.caseId} deskCase={deskCase} onClose={onClose} />)}
        </tbody>
      </table>
    </div>
  );
}
