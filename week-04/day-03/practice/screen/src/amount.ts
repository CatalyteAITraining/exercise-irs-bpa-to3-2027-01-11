/** True for a number such as 1250, 1250.5 or 1250.50. False for an empty field, words, a minus sign, or a third digit after the point. */
export function isAmount(text: string): boolean {
  return /^\d+(\.\d{1,2})?$/.test(text.trim());
}
