/** One note, as the service answers it. */
export interface Note {
  noteId: number;
  text: string;
}

async function send(path: string, token: string, options: RequestInit = {}): Promise<Response> {
  const response = await fetch(path, {
    ...options,
    headers: { 'Content-Type': 'application/json' },
  });
  if (!response.ok) throw new Error(`The service answered ${response.status}`);
  return response;
}

/** Every note, the newest first. */
export async function listNotes(token: string): Promise<Note[]> {
  return (await send('/api/notes', token)).json();
}

/** Writes a note. The answer is the new note, with the number that the service gave it. */
export async function addNote(token: string, text: string): Promise<Note> {
  return (await send('/api/notes', token, { method: 'POST', body: JSON.stringify({ text }) })).json();
}
