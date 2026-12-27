import { useState, type SubmitEvent } from 'react';

/** Opens a case for return R-1003. The only thing you type is the issue. */
export default function QuickCase() {
  const [issue, setIssue] = useState('');
  const [done, setDone] = useState('');
  const [failure, setFailure] = useState('');

  async function save(event: SubmitEvent) {
    event.preventDefault();
    setDone('');
    setFailure('');
    setIssue('');
    try {
      const response = await fetch('/api/cases', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ returnNo: 'R-1003', issue, balanceDue: 0 }),
      });
      if (!response.ok) throw new Error(`The service answered ${response.status}`);
      setDone('The case is open.');
    } catch (error) {
      console.error(error);
      setFailure('The case may not have been opened. What you typed is still here.');
    }
  }

  return (
    <section>
      <h2>Quick case for R-1003</h2>
      <form onSubmit={save}>
        <label htmlFor="issue">Issue</label>
        <input id="issue" value={issue} onChange={(event) => setIssue(event.target.value)} />
        <button type="submit">Open case</button>
      </form>
      <p role="status">{done}</p>
      {failure && <p role="alert" className="error">{failure}</p>}
    </section>
  );
}
