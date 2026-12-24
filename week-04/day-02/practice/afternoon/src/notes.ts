export interface Note {
  noteId: number;
  text: string;
}

/** Supplied. Gives two made-up notes after one second, as a slow service would. */
export function loadNotes(): Promise<Note[]> {
  console.log('loading the notes');
  const notes = [
    { noteId: 2, text: 'Letter sent.' },
    { noteId: 1, text: 'Caller asked for the balance.' },
  ];
  return new Promise((resolve) => setTimeout(() => resolve(notes), 1000));
}
