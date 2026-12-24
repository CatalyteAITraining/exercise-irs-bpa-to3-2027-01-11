export default function Checked() {
  let checked = 0;

  function checkOne() {
    checked = checked + 1;
    console.log('checked is', checked);
  }

  return (
    <section>
      <p>Cases checked: {checked}</p>
      <button type="button" onClick={checkOne}>Check one</button>
    </section>
  );
}
