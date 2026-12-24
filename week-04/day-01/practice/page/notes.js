// The parts of the page that this program works with.
const button =
  document.getElementById('show-hours');
const hours =
  document.getElementById('hours');
const form = document.getElementById('write-note');
const message = document.getElementById('message');
const list = document.getElementById('notes');

// The button changes the page: your lines go here.

/** Makes one table row for one note, and gives it back. */
function rowFor(note) {
  const row = document.createElement('tr');
  // Your cells go here, one for each value.
  return row;
}

/** Runs when somebody sends the form. */
async function saveNote(event) {
  // Your lines go here.
}
form.addEventListener('submit', saveNote);

/** Asks for the notes, and shows them. */
async function loadNotes() {
  // Your lines go here.
}
loadNotes();
