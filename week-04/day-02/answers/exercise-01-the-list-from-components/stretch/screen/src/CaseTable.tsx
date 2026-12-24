import type { Case } from './api';
import CaseRow from './CaseRow';

interface CaseTableProps {
  cases: Case[];
}

/** The desk's cases, or one line when there are none. */
export default function CaseTable({ cases }: CaseTableProps) {
  if (cases.length === 0) {
    return <p>The desk has no cases.</p>;
  }
  // Three dots make a new array first, because sort changes the array it is called on.
  const sorted = [...cases].sort((a, b) => b.balanceDue - a.balanceDue);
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
          </tr>
        </thead>
        <tbody>
          {sorted.map((deskCase) => <CaseRow key={deskCase.caseId} deskCase={deskCase} />)}
        </tbody>
      </table>
    </div>
  );
}
