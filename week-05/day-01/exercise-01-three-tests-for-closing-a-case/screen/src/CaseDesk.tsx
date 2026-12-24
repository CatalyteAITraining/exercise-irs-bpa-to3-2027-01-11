import { useEffect, useState } from 'react';
import { closeCase, listCases, Refusal, type Case } from './api';
import CaseForm from './CaseForm';
import CaseTable from './CaseTable';

interface CaseDeskProps {
  token: string;
}

/** The desk's page: the form and the list. */
export default function CaseDesk({ token }: CaseDeskProps) {
  // Both the form and the table need the cases, so their parent keeps them.
  const [cases, setCases] = useState<Case[]>([]);
  const [state, setState] = useState<'loading' | 'failed' | 'ready'>('loading');
  const [refused, setRefused] = useState('');

  function load(signal?: AbortSignal) {
    setState('loading');
    listCases(token, signal)
      .then((found) => {
        setCases(found);
        setState('ready');
      })
      .catch(() => {
        // A call that we stopped ourselves is not a failure.
        if (!signal?.aborted) setState('failed');
      });
  }

  // Supplied. The list may arrive while a new case is still on its way. Given a function, setCases starts from the
  // list of that moment. With [opened, ...cases] it would start from the list of before, and lose what has arrived.
  function addToList(opened: Case) {
    setCases((latest) => [opened, ...latest]);
  }

  async function close(caseId: number) {
    setRefused('');
    try {
      const closed = await closeCase(token, caseId);
      setCases((latest) => latest.map((one) => (one.caseId === caseId ? closed : one)));
    } catch (error) {
      if (error instanceof Refusal && error.status === 403) setRefused('Only a supervisor can close a case.');
      else if (error instanceof Refusal && error.code === 'BALANCE_TOO_HIGH') setRefused(`Case ${caseId} still owes too much to be closed.`);
      else setRefused(`Case ${caseId} may not have been closed.`);
    }
  }

  useEffect(() => {
    // In development React runs an effect twice, to test that it can be stopped. So the first call is stopped.
    const stop = new AbortController();
    load(stop.signal);
    return () => stop.abort();
  }, [token]);

  return (
    <div className="desk">
      <section>
        <h2>Open a case</h2>
        <CaseForm token={token} onOpened={addToList} />
      </section>
      <section>
        <h2>Cases</h2>
        {/* This line stays on the page and only its words change, so that a screen reader notices them. */}
        <p role="status">{state === 'loading' ? 'Loading the cases...' : ''}</p>
        {state === 'failed' && (
          <div role="alert">
            <p>The cases could not be loaded.</p>
            <button type="button" onClick={() => load()}>Try again</button>
          </div>
        )}
        {refused && <p role="alert" className="error">{refused}</p>}
        {state === 'ready' && <CaseTable cases={cases} onClose={close} />}
      </section>
    </div>
  );
}
