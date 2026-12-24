import CaseTable from './CaseTable';
import { sampleCases } from './sampleCases';

export default function App() {
  return (
    <main>
      <h1>Case desk</h1>
      <div className="desk">
        <section>
          <h2>Open a case</h2>
          {/* Your CaseForm goes here. Give it a function. */}
        </section>
        <section>
          <h2>Cases</h2>
          <CaseTable cases={sampleCases} />
        </section>
      </div>
    </main>
  );
}
