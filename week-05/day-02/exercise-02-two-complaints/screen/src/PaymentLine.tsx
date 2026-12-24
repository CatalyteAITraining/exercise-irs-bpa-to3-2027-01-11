import type { PaymentSummary } from './api';

interface PaymentLineProps {
  summary: PaymentSummary;
}

/** The payments of one case, in one line. */
export default function PaymentLine({ summary }: PaymentLineProps) {
  if (summary.payments === 0) {
    return <p role="status">Case {summary.caseId} has no payments.</p>;
  }
  return (
    <p role="status">
      Case {summary.caseId}: {summary.payments} {summary.payments === 1 ? 'payment' : 'payments'}, {summary.paid.toFixed(2)} in all.
      {summary.lastPostedOn ? ` The last one was posted on ${summary.lastPostedOn}.` : ' None is posted yet.'}
    </p>
  );
}
