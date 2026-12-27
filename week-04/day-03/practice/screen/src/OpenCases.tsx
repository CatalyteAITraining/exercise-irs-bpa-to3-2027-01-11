import { useEffect, useState } from 'react';

/** How many cases are open. The service has no count, so the screen asks for all cases. */
export default function OpenCases() {
  const [count, setCount] = useState(0);
  const [state, setState] = useState<'loading' | 'ready'>('loading');

  async function load(signal?: AbortSignal) {
    setState('loading');
    try {
      const response = await fetch('/api/cases', { signal });
      if (!response.ok) throw new Error(`The service answered ${response.status}`);
      const cases: { status: string }[] = await response.json();
      setCount(cases.filter((one) => one.status === 'open').length);
      setState('ready');
    } catch (error) {
      // Yours: today a failure is lost here.
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <section>
      <h2>Open cases</h2>
      <p role="status">{state === 'loading' ? 'Counting the cases...' : ''}</p>
      {state === 'ready' && <p>Open now: {count}</p>}
    </section>
  );
}
