import { useEffect, useState } from 'react';
import { listCases, type Case } from './api';
import CaseForm from './CaseForm';
import CaseTable from './CaseTable';

export default function App() {
  // Both the form and the table need the cases, so their parent keeps them.
  const [cases, setCases] = useState<Case[]>([]);
  // Supplied. The call for the list is always in one of these three states.
  const [state, setState] = useState<'loading' | 'failed' | 'ready'>('loading');

  async function load(signal?: AbortSignal) {
    setState('loading');
    try {
      setCases(await listCases(signal));
      setState('ready');
    } catch (error) {
      // A call that we stopped ourselves is not a failure.
      if (!signal?.aborted) {
        console.error(error);
        setState('failed');
      }
    }
  }

  // Supplied. The list may arrive while a new case is still on its way. Given a function, setCases starts from the
  // list of that moment. With [opened, ...cases] it would start from the list of before, and lose what has arrived.
  function addToList(opened: Case) {
    setCases((latest) => [opened, ...latest]);
  }

  useEffect(() => {
    // In development React runs an effect twice, to test that it can be stopped. So the first call is stopped.
    const stop = new AbortController();
    load(stop.signal);
    return () => stop.abort();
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
          <CaseForm onOpened={addToList} />
        </section>
        <section>
          <h2>Cases</h2>
          {/* Supplied. This line stays on the page and only its words change, so that a screen reader notices them. */}
          <p role="status">{state === 'loading' ? 'Loading the cases...' : ''}</p>
          {state === 'failed' && (
            <div role="alert">
              <p>The cases could not be loaded.</p>
              <button type="button" onClick={() => load()}>Try again</button>
            </div>
          )}
          {state === 'ready' && <CaseTable cases={cases} />}
        </section>
      </div>
    </main>
  );
}
