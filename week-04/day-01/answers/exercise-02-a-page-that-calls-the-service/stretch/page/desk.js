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
    // textContent shows any text as it is. innerHTML would run a tag that somebody typed as an issue.
    cell.textContent = value;
    row.append(cell);
  }
  return row;
}

/** Asks the service for all cases, and shows them. */
async function loadCases() {
  try {
    const response = await fetch('/api/cases');
    // fetch does not count an answer like 500 as a failure, so we look ourselves.
    if (!response.ok) throw new Error(`The service answered ${response.status}`);
    for (const deskCase of await response.json()) {
      list.append(rowFor(deskCase));
    }
  } catch (error) {
    console.error(error);
    message.textContent = 'The cases could not be loaded.';
  }
}

/** Sends what is in the form to the service, and puts the new case in the list. */
async function openCase(event) {
  // Without this, the browser loads the page again.
  event.preventDefault();
  message.textContent = '';
  const button = form.querySelector('button');
  button.disabled = true;
  const newCase = {
    returnNo: document.getElementById('return-no').value,
    issue: document.getElementById('issue').value,
    balanceDue: Number(document.getElementById('balance-due').value),
  };
  try {
    const response = await fetch('/api/cases', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newCase),
    });
    if (response.status === 404) {
      message.textContent = 'The desk has no return with this number.';
      return;
    }
    if (!response.ok) throw new Error(`The service answered ${response.status}`);
    list.prepend(rowFor(await response.json()));
    form.reset();
  } catch (error) {
    console.error(error);
    message.textContent = 'The case was not opened.';
  } finally {
    // Also after a return and after a failure, or the worker could never press it again.
    button.disabled = false;
  }
}

form.addEventListener('submit', openCase);
loadCases();
