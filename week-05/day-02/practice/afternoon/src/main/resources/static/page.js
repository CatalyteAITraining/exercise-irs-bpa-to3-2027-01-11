// The page asks for the rooms once, and for an average when somebody presses a button.
let rooms = [];

async function load() {
  const response = await fetch('/api/rooms?office=1');
  const answer = await response.json();
  rooms = answer.rooms;
  document.querySelector('#how-many').textContent = answer.total ?? 0;
  for (const room of rooms) {
    const row = document.querySelector('#rows').insertRow();
    row.insertCell().textContent = room.roomId;
    row.insertCell().textContent = room.name;
    row.insertCell().textContent = room.seats;
    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = 'Average';
    button.addEventListener('click', () => showAverage(room.roomId, button));
    row.insertCell().append(button);
  }
}

async function showAverage(roomId, button) {
  const response = await fetch(`/api/rooms/${roomId}/average`);
  if (!response.ok) {
    button.after(' could not be loaded');
    return;
  }
  const answer = await response.json();
  button.after(` ${answer.hours}`);
}

function showLargest() {
  const largest = rooms.reduce((a, b) => (a.seats > b.seats ? a : b));
  document.querySelector('#anwser').textContent = `${largest.name}, ${largest.seats} seats`;
}

document.querySelector('#largest').addEventListener('click', showLargest);
load();
