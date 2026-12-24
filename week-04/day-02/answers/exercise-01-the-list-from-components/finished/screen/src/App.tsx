import CaseTable from './CaseTable';
import { sampleCases } from './sampleCases';

export default function App() {
  return (
    <main>
      <h1>Case desk</h1>
      <section>
        <h2>Cases</h2>
        <CaseTable cases={sampleCases} />
      </section>
    </main>
  );
}
