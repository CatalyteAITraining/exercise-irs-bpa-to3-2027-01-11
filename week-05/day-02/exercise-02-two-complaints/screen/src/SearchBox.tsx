import { useState, type SubmitEvent } from 'react';

interface SearchBoxProps {
  /** Call this with the text to look for. An empty text means every case. */
  onFind: (text: string) => void;
}

/** Looks for cases by a part of their issue. */
export default function SearchBox({ onFind }: SearchBoxProps) {
  const [text, setText] = useState('');

  function find(event: SubmitEvent) {
    event.preventDefault();
    onFind(text.trim());
  }

  return (
    <form role="search" className="search" onSubmit={find}>
      <label htmlFor="find">Find cases</label>
      <input id="find" value={text} onChange={(event) => setText(event.target.value)} />
      <button type="submit">Find</button>
    </form>
  );
}
