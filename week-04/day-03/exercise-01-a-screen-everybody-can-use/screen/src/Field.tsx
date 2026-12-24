interface FieldProps {
  id: string;
  label: string;
  value: string;
  onChange: (value: string) => void;
  /** The message to show at this field. Leave it out when the field is right. */
  error?: string;
}

/** One labeled input, with room for a message about it. */
export default function Field({ id, label, value, onChange, error }: FieldProps) {
  // Supplied. The id for this field's message. It is different for each field: issue-error, for example.
  const messageId = `${id}-error`;

  return (
    <>
      <label>{label}</label>
      <input
        id={id}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        aria-invalid={error ? true : undefined}
      />
      {error && <p className="error">{error}</p>}
    </>
  );
}
