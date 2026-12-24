# A saved explanation from an assistant

It was asked: "Explain this COBOL routine to me." It got `CDPLN100.cbl` and `CDPLNREC.cpy`. It never saw the samples.

---

`CDPLN100` splits the balance of a case into monthly payments. It is called once for each case and reads no files.

1. **Nothing owed.** A balance of zero or less gets no plan. The status is `10`.
2. **Small balances.** A balance under 50.00 is paid in full, in one payment and without a charge. The status is `20`.
3. **Months.** When nobody asked for a number of months, the routine starts from 12. A plan has at most 24 months, or 36 when the balance is over 10,000.00.
4. **Office 14.** A taxpayer of office 14 who asks for 12 months gets 11. When no number was asked for, the usual 12 applies, as in every other office.
5. **Charge.** A charge of 1.25 percent is added to the balance.
6. **Payments.** The total is divided by the number of months. When that gives less than 25.00, the payment is 25.00.
7. **Winter relief.** From December to February, the payment is lowered to 90 percent, rounded to the cent.
8. **Last payment.** It takes what the other payments leave.
