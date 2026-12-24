import { StrictMode, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

/** A heading, one line of text, and two boxes that work as buttons with a mouse. You change nothing here. */
function TwoBoxes() {
  const [count, setCount] = useState(0);
  return (
    <main>
      <h1>Calls today</h1>
      <p>Calls: {count}</p>
      <div className="button" onClick={() => setCount(count + 1)}>One more</div>
      <div className="button" onClick={() => setCount(0)}>Start again</div>
    </main>
  );
}

createRoot(document.getElementById('root')!).render(<StrictMode><TwoBoxes /></StrictMode>);
