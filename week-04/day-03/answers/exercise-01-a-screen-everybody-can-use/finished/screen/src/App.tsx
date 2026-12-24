import { useEffect, useState } from 'react';
import { listCases, type Case } from './api';
import CaseForm from './CaseForm';
import CaseTable from './CaseTable';

export default function App() {
  // Both the form and the table need the cases, so their parent keeps them.
  const [cases, setCases] = useState<Case[]>([]);

  // This afternoon: what the person sees while this waits, and when it fails.
  useEffect(() => {
    listCases().then((found) => setCases(found));
  }, []);

  return (
    <main>
      <div className="top">
        <img src="/desk.svg" alt="" />
        <h1>Case desk</h1>
      </div>
      <div className="desk">
        <section>
          <h2>Open a case</h2>
          <CaseForm onOpened={(opened) => setCases([opened, ...cases])} />
        </section>
        <section>
          <h2>Cases</h2>
          <CaseTable cases={cases} />
        </section>
      </div>
    </main>
  );
}
