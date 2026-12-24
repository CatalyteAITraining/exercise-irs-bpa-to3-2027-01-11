import { useState } from 'react';

/** The morning's page: a list of people to call back. It looks finished, and some people can't use it. */
export default function CallBack() {
  const [phone, setPhone] = useState('');
  const [time, setTime] = useState('');
  const [message, setMessage] = useState('');
  const [calls, setCalls] = useState<string[]>([]);

  function add() {
    if (!phone.trim()) {
      setMessage('Give a phone number.');
      return;
    }
    setMessage('');
    setCalls([`${phone}, ${time || 'any time'}`, ...calls]);
  }

  return (
    <main>
      <img src="/phone.svg" />
      <h1>Call-back list</h1>
      <p className="hint">We call back on working days only.</p>

      <label>Phone number</label>
      <input id="phone" value={phone} onChange={(event) => setPhone(event.target.value)} />
      {message && <p className="error">{message}</p>}

      <label>Best time</label>
      <input id="time" value={time} onChange={(event) => setTime(event.target.value)} />

      <div className="button" onClick={add}>Add to the list</div>

      <h2>To call</h2>
      <ul>{calls.map((call) => <li key={call}>{call}</li>)}</ul>
    </main>
  );
}
