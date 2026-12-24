// The parts of the page that this program works with.
const form = document.getElementById('open-case');
const message = document.getElementById('message');
const list = document.getElementById('cases');

/** Makes one table row for one case, and gives it back. */
function rowFor(deskCase) {
  const row = document.createElement('tr');
  const values = [deskCase.caseId, deskCase.returnNo, deskCase.issue, deskCase.status, deskCase.openedOn,
    deskCase.balanceDue.toFixed(2)];
  for (const value of values) {
    const cell = document.createElement('td');
    cell.textContent = value;
    row.append(cell);
  }
  return row;
}

/** Asks the service for all cases, and shows them. */
async function loadCases() {
}

/** Sends what is in the form to the service, and puts the new case in the list. */
async function openCase(event) {
}

form.addEventListener('submit', openCase);
loadCases();
