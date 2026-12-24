import type { Office } from './worker';

const office: Office = 'Akron';

export default function App() {
  return (
    <main>
      <h1>Case workers</h1>
      <p>{office}</p>
    </main>
  );
}
