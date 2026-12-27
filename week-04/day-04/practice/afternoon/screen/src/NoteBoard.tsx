import { useEffect, useState, type SubmitEvent } from 'react';
import { addNote, listNotes, type Note } from './api';

/** The board: a form for one note, and the list. */
export default function NoteBoard({ token }: { token: string }) {
  const [notes, setNotes] = useState<Note[]>([]);
  const [text, setText] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    setMessage('');
    listNotes(token).then(setNotes).catch((error) => {
      console.error(error);
      setMessage('The notes could not be loaded.');
    });
  }, [token]);

  async function save(event: SubmitEvent) {
    event.preventDefault();
    setMessage('');
    try {
      const added = await addNote(token, text);
      // The new note comes from the service's answer.
      setNotes((before) => [added, ...before]);
      setText('');
    } catch (error) {
      console.error(error);
      setMessage('The note was not saved.');
    }
  }

  return (
    <>
      <form onSubmit={save}>
        <label htmlFor="note">Note</label>
        <input id="note" value={text} onChange={(event) => setText(event.target.value)} />
        <button type="submit">Save note</button>
      </form>
      {message && <p role="alert">{message}</p>}
      <ul>
        {notes.map((note) => <li key={note.noteId}>{note.text}</li>)}
      </ul>
    </>
  );
}
